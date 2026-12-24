package com.ordana.immersive_weathering.data.block_growths;

import com.google.common.base.Suppliers;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.ordana.immersive_weathering.ImmersiveWeathering;
import com.ordana.immersive_weathering.configs.CommonConfigs;
import com.ordana.immersive_weathering.data.block_growths.growths.ConfigurableBlockGrowth;
import com.ordana.immersive_weathering.data.block_growths.growths.IBlockGrowth;
import com.ordana.immersive_weathering.data.block_growths.growths.builtin.BuiltinBlockGrowth;
import com.ordana.immersive_weathering.data.block_growths.growths.builtin.NoOpBlockGrowth;
import com.ordana.immersive_weathering.data.RegistryJsonReloadListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

import java.io.FileWriter;
import java.util.*;
import java.util.function.Supplier;

public class BlockGrowthHandler extends RegistryJsonReloadListener {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create(); //json object that will write stuff

    //these need to be as fast as possible as tick will be called very often
    //block specific growth. fast access with map
    private static final Map<TickSource, Map<Block, Set<IBlockGrowth>>> GROWTH_FOR_BLOCK = new EnumMap<>(TickSource.class);
    //set or universal ones
    private static final Map<TickSource, Set<IBlockGrowth>> UNIVERSAL_GROWTHS = new EnumMap<>(TickSource.class);

    private static List<IBlockGrowth> LOADED_GROWTHS = List.of();

    public BlockGrowthHandler(HolderLookup.Provider registries) {
        super(registries, "block_growths");
    }

    public static Optional<Set<IBlockGrowth>> getBlockGrowths(TickSource source, Block block) {
        return Optional.ofNullable(GROWTH_FOR_BLOCK.get(source)).map(m -> m.get(block));
    }

    //TODO: change event for lighting
    public static void tickBlock(TickSource source, BlockState state, ServerLevel level, BlockPos pos) {
        if (!CommonConfigs.BLOCK_GROWTHS.get()) return;

        //TODO: move this line to data pack self predicate
        if (state.getBlock() instanceof IConditionalGrowingBlock cb && !cb.canGrow(state)) return;

        Supplier<Holder<Biome>> biome = Suppliers.memoize(() -> level.getBiome(pos));

        var universalGroup = UNIVERSAL_GROWTHS.get(source);

        if (universalGroup != null) {
            for (var config : universalGroup) {
                config.tryGrowing(pos, state, level, biome);
            }
        }
        var growth = getBlockGrowths(source, state.getBlock());
        if (growth.isPresent()) {
            for (var config : growth.get()) {
                config.tryGrowing(pos, state, level, biome);
            }
        }
    }

    //called by mixin
    public static void performSkyAccessTick(ServerLevel level, LevelChunk levelChunk, int randomTickSpeed) {
        ChunkPos chunkpos = levelChunk.getPos();

        float chance = randomTickSpeed / (3f * 16f);
        int minX = chunkpos.getMinBlockX();
        int minZ = chunkpos.getMinBlockZ();
        boolean isRaining = level.isRaining();
        do {
            if (chance > level.getRandom().nextFloat()) {

                BlockPos firstAirPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, level.getBlockRandomPos(minX, 0, minZ, 15));
                BlockPos targetPos = firstAirPos.below();
                BlockState state = level.getBlockState(targetPos);

                TickSource source = TickSource.CLEAR_SKY;
                if (isRaining) {
                    Biome biome = level.getBiome(targetPos).value();
                    Biome.Precipitation precipitation = biome.getPrecipitationAt(targetPos, level.getSeaLevel());
                    source = precipitation == Biome.Precipitation.SNOW ? TickSource.SNOW : TickSource.RAIN;
                }
                tickBlock(source, state, level, new BlockPos(targetPos));
            }
            chance--;
        } while (chance > 0);
    }

    @Override
    protected void parse(Map<Identifier, JsonElement> jsonMap, HolderLookup.Provider registryAccess) {
        Map<Identifier, JsonElement> map = new HashMap<>();
        for (var e : jsonMap.entrySet()) {
            map.put(e.getKey(), e.getValue().deepCopy());
        }

        List<IBlockGrowth> growths = new ArrayList<>();

        for (var e : map.entrySet()) {
            String name = e.getKey().getPath();
            //blacklist
            if (CommonConfigs.DISABLED_GROWTHS.get().contains(name.toLowerCase(Locale.ROOT))) continue;

            var json = e.getValue();
            DataResult<? extends IBlockGrowth> result;
            if (json instanceof JsonObject jo && jo.has("builtin")) {
                result = BuiltinBlockGrowth.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registryAccess), json);
            } else {
                result = ConfigurableBlockGrowth.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registryAccess), json);
            }
            var o = result.resultOrPartial(error -> ImmersiveWeathering.LOGGER.error("Failed to read block growth JSON object for {} : {}", e.getKey(), error));
            if (o.isPresent() && !(o.get() instanceof NoOpBlockGrowth)) {
                growths.add(o.get());
            }
        }
        ImmersiveWeathering.LOGGER.info("Loaded {} block growths configurations", map.size());

        LOADED_GROWTHS = List.copyOf(growths);
    }

    /**
     * Sorts the loaded growths by tick source and owner block. The owners can come from block tags, thus call this
     * method after the server binds the tags.
     */
    public static void bindOwners() {
        GROWTH_FOR_BLOCK.clear();
        UNIVERSAL_GROWTHS.clear();

        for (var config : LOADED_GROWTHS) {
            var owners = config.getOwners();
            for (var s : config.getTickSources()) {
                if (owners == null) { // A growth without owners applies to all blocks.
                    UNIVERSAL_GROWTHS.computeIfAbsent(s, e -> new HashSet<>()).add(config);
                } else {
                    var group = GROWTH_FOR_BLOCK.computeIfAbsent(s, e -> Maps.newIdentityHashMap());
                    owners.forEach(b -> group.computeIfAbsent(b, k -> new HashSet<>()).add(config));
                }
            }
        }
        int blocks = GROWTH_FOR_BLOCK.values().stream().mapToInt(Map::size).sum();
        ImmersiveWeathering.LOGGER.info("Bound {} block growths to {} blocks", LOADED_GROWTHS.size(), blocks);
    }

    //debug

    private void writeToFile(final ConfigurableBlockGrowth obj, FileWriter writer) {
        DataResult<JsonElement> r = ConfigurableBlockGrowth.CODEC.encodeStart(JsonOps.INSTANCE, obj);
        r.result().ifPresent(a -> GSON.toJson(sortJson(a.getAsJsonObject()), writer));
    }

    private JsonObject sortJson(JsonObject jsonObject) {
        try {
            Map<String, JsonElement> joToMap = new TreeMap<>();
            jsonObject.entrySet().forEach(e -> {
                var j = e.getValue();
                if (j instanceof JsonObject jo) j = sortJson(jo);
                joToMap.put(e.getKey(), j);
            });
            JsonObject sortedJSON = new JsonObject();
            joToMap.forEach(sortedJSON::add);
            return sortedJSON;
        } catch (Exception ignored) {
        }
        return jsonObject;
    }
}
