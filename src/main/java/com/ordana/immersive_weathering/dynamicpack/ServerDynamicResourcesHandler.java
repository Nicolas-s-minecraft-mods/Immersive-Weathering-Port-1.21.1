package com.ordana.immersive_weathering.dynamicpack;

import com.ordana.immersive_weathering.ImmersiveWeathering;
import com.ordana.immersive_weathering.configs.CommonConfigs;
import com.ordana.immersive_weathering.reg.ModBlocks;
import com.ordana.immersive_weathering.reg.ModItems;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.resources.ResType;
import net.mehvahdjukaar.moonlight.api.resources.SimpleTagBuilder;
import net.mehvahdjukaar.moonlight.api.resources.StaticResource;
import net.mehvahdjukaar.moonlight.api.resources.pack.DynamicServerResourceProvider;
import net.mehvahdjukaar.moonlight.api.resources.pack.PackGenerationStrategy;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceGenTask;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceSink;
import net.mehvahdjukaar.moonlight.api.set.leaves.LeavesType;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

/**
 * Generates the data of the leaf piles of the modded leaves: the block tag, the item tag, the loot tables and the
 * recipes.
 */
public class ServerDynamicResourcesHandler extends DynamicServerResourceProvider {

    public ServerDynamicResourcesHandler() {
        super(ImmersiveWeathering.res("generated_pack"), PackGenerationStrategy.REGEN_ON_EVERY_RELOAD);
    }

    @Override
    protected boolean generateDebugResources() {
        return PlatHelper.isDev() || CommonConfigs.DEBUG_RESOURCES.get();
    }

    @Override
    protected Collection<String> gatherSupportedNamespaces() {
        return List.of(ImmersiveWeathering.MOD_ID);
    }

    @Override
    protected void regenerateDynamicAssets(Consumer<ResourceGenTask> executor) {
        executor.accept(this::generate);
    }

    private void generate(ResourceManager manager, ResourceSink sink) {
        sink.addTag(SimpleTagBuilder.of(ImmersiveWeathering.res("leaf_piles"))
                .addEntries(ModBlocks.LEAF_PILES.values()), Registries.BLOCK);

        sink.addTag(SimpleTagBuilder.of(ImmersiveWeathering.res("leaf_piles"))
                .addEntries(ModItems.LEAF_PILES.values()), Registries.ITEM);

        sink.addTag(SimpleTagBuilder.of(ImmersiveWeathering.res("bark"))
                .addEntries(ModItems.BARK.values()), Registries.ITEM);

        StaticResource lootTable = StaticResource.getOrLog(manager,
                ResType.BLOCK_LOOT_TABLES.getPath(ImmersiveWeathering.res("oak_leaf_pile")));
        StaticResource recipe = StaticResource.getOrLog(manager,
                ResType.RECIPES.getPath(ImmersiveWeathering.res("oak_leaf_pile")));

        for (LeavesType leafType : ModBlocks.LEAF_PILES.keySet()) {
            if (leafType.isVanilla()) continue;

            String id = leafType.getNamespace() + "/" + leafType.getTypeName() + "_leaf_pile";
            String leavesId = Utils.getID(leafType.leaves).toString();

            for (StaticResource template : new StaticResource[]{lootTable, recipe}) {
                if (template == null) continue;
                try {
                    addLeafPileJson(sink, template, id, leavesId);
                } catch (Exception ex) {
                    ImmersiveWeathering.LOGGER.error("Failed to generate the leaf pile data {} for {}",
                            template.location, leafType, ex);
                }
            }
        }
    }

    /**
     * Copies a resource of the oak leaf pile and replaces the oak leaf pile and the oak leaves with the given IDs.
     */
    private static void addLeafPileJson(ResourceSink sink, StaticResource resource, String id, String leafBlockId) {
        String string = new String(resource.data, StandardCharsets.UTF_8);
        String path = resource.location.getPath().replace("oak_leaf_pile", id);

        string = string.replace("oak_leaf_pile", id);
        string = string.replace("minecraft:oak_leaves", leafBlockId);

        Identifier newRes = ImmersiveWeathering.res(path);
        sink.addBytes(newRes, string.getBytes(StandardCharsets.UTF_8), ResType.GENERIC);
    }
}
