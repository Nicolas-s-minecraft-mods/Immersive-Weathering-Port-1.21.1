package com.ordana.immersive_weathering.reg;

import com.ordana.immersive_weathering.blocks.ModPropaguleBlock;
import com.ordana.immersive_weathering.blocks.cracked.*;
import com.ordana.immersive_weathering.blocks.mossy.*;
import com.ordana.immersive_weathering.blocks.rusty.Rustable;
import com.ordana.immersive_weathering.blocks.rusty.RustableBarsBlock;
import com.ordana.immersive_weathering.blocks.rusty.RustableDoorBlock;
import com.ordana.immersive_weathering.blocks.rusty.RustableTrapdoorBlock;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Gives the factories that replace some vanilla blocks with weathering blocks: stone and bricks become mossy or
 * crack, and iron bars, doors and trapdoors rust. The mixin {@code BlocksMixin} uses these factories when
 * {@link Blocks} registers the vanilla blocks.
 *
 * <p>Each factory gets the vanilla properties, with the vanilla block ID. A factory must not read a block that
 * vanilla registers later. The suppliers in the factories read the other blocks and the items later.
 */
public final class VanillaBlockReplacements {

    private static final Map<String, Function<BlockBehaviour.Properties, Block>> REPLACEMENTS = create();

    private VanillaBlockReplacements() {
    }

    /**
     * @param path the path of the vanilla block ID, for example {@code stone_bricks}
     * @return the replacement factory, or null if the block keeps its vanilla factory
     */
    public static @Nullable Function<BlockBehaviour.Properties, Block> get(String path) {
        return REPLACEMENTS.get(path);
    }

    private static Map<String, Function<BlockBehaviour.Properties, Block>> create() {
        Map<String, Function<BlockBehaviour.Properties, Block>> map = new HashMap<>();
        map.put("mangrove_propagule", p -> new ModPropaguleBlock(p));
        map.put("bricks", p -> new CrackableMossableBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> Items.BRICK, p));
        map.put("brick_slab", p -> new CrackableMossableSlabBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> Items.BRICK, p));
        map.put("brick_stairs", p -> new CrackableMossableStairsBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> Items.BRICK, () -> Blocks.BRICKS, p));
        map.put("brick_wall", p -> new CrackableMossableWallBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> Items.BRICK, p));
        map.put("stone", p -> new MossableBlock(Mossable.MossLevel.UNAFFECTED, p));
        map.put("stone_slab", p -> new MossableSlabBlock(Mossable.MossLevel.UNAFFECTED, p));
        map.put("stone_stairs", p -> new MossableStairsBlock(Mossable.MossLevel.UNAFFECTED, () -> Blocks.STONE, p));
        map.put("cobblestone", p -> new MossableBlock(Mossable.MossLevel.UNAFFECTED, p));
        map.put("cobblestone_slab", p -> new MossableSlabBlock(Mossable.MossLevel.UNAFFECTED, p));
        map.put("cobblestone_stairs", p -> new MossableStairsBlock(Mossable.MossLevel.UNAFFECTED, () -> Blocks.COBBLESTONE, p));
        map.put("cobblestone_wall", p -> new MossableWallBlock(Mossable.MossLevel.UNAFFECTED, p));
        map.put("stone_bricks", p -> new CrackableMossableBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> ModItems.STONE_BRICK.get(), p));
        map.put("stone_brick_slab", p -> new CrackableMossableSlabBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> ModItems.STONE_BRICK.get(), p));
        map.put("stone_brick_stairs", p -> new CrackableMossableStairsBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> ModItems.STONE_BRICK.get(), () -> Blocks.STONE_BRICKS, p));
        map.put("stone_brick_wall", p -> new CrackableMossableWallBlock(Mossable.MossLevel.UNAFFECTED, Crackable.CrackLevel.UNCRACKED, () -> ModItems.STONE_BRICK.get(), p));
        map.put("chiseled_stone_bricks", p -> new MossableBlock(Mossable.MossLevel.UNAFFECTED, p));
        map.put("mossy_stone_bricks", p -> new MossyBlock(Mossable.MossLevel.MOSSY, p));
        map.put("mossy_stone_brick_slab", p -> new MossySlabBlock(Mossable.MossLevel.MOSSY, p));
        map.put("mossy_stone_brick_stairs", p -> new MossyStairsBlock(Mossable.MossLevel.MOSSY, () -> Blocks.MOSSY_STONE_BRICKS, p));
        map.put("mossy_stone_brick_wall", p -> new MossyWallBlock(Mossable.MossLevel.MOSSY, p));
        map.put("mossy_cobblestone", p -> new MossyBlock(Mossable.MossLevel.MOSSY, p));
        map.put("mossy_cobblestone_slab", p -> new MossySlabBlock(Mossable.MossLevel.MOSSY, p));
        map.put("mossy_cobblestone_stairs", p -> new MossyStairsBlock(Mossable.MossLevel.MOSSY, () -> Blocks.MOSSY_COBBLESTONE, p));
        map.put("mossy_cobblestone_wall", p -> new MossyWallBlock(Mossable.MossLevel.MOSSY, p));
        map.put("polished_blackstone_bricks", p -> new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.BLACKSTONE_BRICK.get(), p));
        map.put("polished_blackstone_brick_slab", p -> new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.BLACKSTONE_BRICK.get(), p));
        map.put("polished_blackstone_brick_stairs", p -> new CrackableStairsBlock(Crackable.CrackLevel.UNCRACKED, () -> Blocks.POLISHED_BLACKSTONE_BRICKS, () -> ModItems.BLACKSTONE_BRICK.get(), p));
        map.put("polished_blackstone_brick_wall", p -> new CrackableWallBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.BLACKSTONE_BRICK.get(), p));
        map.put("cracked_polished_blackstone_bricks", p -> new CrackedBlock(Crackable.CrackLevel.CRACKED, () -> ModItems.BLACKSTONE_BRICK.get(), p));
        map.put("cracked_stone_bricks", p -> new CrackedBlock(Crackable.CrackLevel.CRACKED, () -> ModItems.STONE_BRICK.get(), p));
        map.put("cracked_deepslate_bricks", p -> new CrackedBlock(Crackable.CrackLevel.CRACKED, () -> ModItems.DEEPSLATE_BRICK.get(), p));
        map.put("cracked_deepslate_tiles", p -> new CrackedBlock(Crackable.CrackLevel.CRACKED, () -> ModItems.DEEPSLATE_TILE.get(), p));
        map.put("deepslate_bricks", p -> new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_BRICK.get(), p));
        map.put("deepslate_brick_slab", p -> new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_BRICK.get(), p));
        map.put("deepslate_brick_stairs", p -> new CrackableStairsBlock(Crackable.CrackLevel.UNCRACKED, () -> Blocks.DEEPSLATE_BRICKS, () -> ModItems.DEEPSLATE_BRICK.get(), p));
        map.put("deepslate_brick_wall", p -> new CrackableWallBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_BRICK.get(), p));
        map.put("deepslate_tiles", p -> new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_TILE.get(), p));
        map.put("deepslate_tile_slab", p -> new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_TILE.get(), p));
        map.put("deepslate_tile_stairs", p -> new CrackableStairsBlock(Crackable.CrackLevel.UNCRACKED, () -> Blocks.DEEPSLATE_TILES, () -> ModItems.DEEPSLATE_TILE.get(), p));
        map.put("deepslate_tile_wall", p -> new CrackableWallBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.DEEPSLATE_TILE.get(), p));
        map.put("nether_bricks", p -> new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> Items.NETHER_BRICK, p));
        map.put("nether_brick_slab", p -> new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> Items.NETHER_BRICK, p));
        map.put("nether_brick_stairs", p -> new CrackableStairsBlock(Crackable.CrackLevel.UNCRACKED, () -> Blocks.NETHER_BRICKS, () -> Items.NETHER_BRICK, p));
        map.put("nether_brick_wall", p -> new CrackableWallBlock(Crackable.CrackLevel.UNCRACKED, () -> Items.NETHER_BRICK, p));
        map.put("cracked_nether_bricks", p -> new CrackedBlock(Crackable.CrackLevel.CRACKED, () -> Items.NETHER_BRICK, p));
        map.put("prismarine_bricks", p -> new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.PRISMARINE_BRICK.get(), p));
        map.put("prismarine_brick_slab", p -> new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.PRISMARINE_BRICK.get(), p));
        map.put("prismarine_brick_stairs", p -> new CrackableStairsBlock(Crackable.CrackLevel.UNCRACKED, () -> Blocks.PRISMARINE_BRICKS, () -> ModItems.PRISMARINE_BRICK.get(), p));
        map.put("end_stone_bricks", p -> new CrackableBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.END_STONE_BRICK.get(), p));
        map.put("end_stone_brick_slab", p -> new CrackableSlabBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.END_STONE_BRICK.get(), p));
        map.put("end_stone_brick_stairs", p -> new CrackableStairsBlock(Crackable.CrackLevel.UNCRACKED, () -> Blocks.END_STONE_BRICKS, () -> ModItems.END_STONE_BRICK.get(), p));
        map.put("end_stone_brick_wall", p -> new CrackableWallBlock(Crackable.CrackLevel.UNCRACKED, () -> ModItems.END_STONE_BRICK.get(), p));
        map.put("iron_bars", p -> new RustableBarsBlock(Rustable.RustLevel.UNAFFECTED, p));
        map.put("iron_door", p -> new RustableDoorBlock(Rustable.RustLevel.UNAFFECTED, p));
        map.put("iron_trapdoor", p -> new RustableTrapdoorBlock(Rustable.RustLevel.UNAFFECTED, p));
        return map;
    }
}
