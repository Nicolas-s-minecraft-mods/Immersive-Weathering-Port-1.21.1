package com.ordana.immersive_weathering.reg;

import com.ordana.immersive_weathering.ImmersiveWeathering;
import com.ordana.immersive_weathering.blocks.LeafPileBlock;
import com.ordana.immersive_weathering.items.*;
import com.ordana.immersive_weathering.items.materials.IcicleToolMaterial;
import net.mehvahdjukaar.moonlight.api.item.WoodBasedItem;
import net.mehvahdjukaar.moonlight.api.misc.Registrator;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.moonlight.api.set.BlockSetAPI;
import net.mehvahdjukaar.moonlight.api.set.leaves.LeavesType;
import net.mehvahdjukaar.moonlight.api.set.leaves.LeavesTypeRegistry;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class ModItems {

    public static void init() {
        BlockSetAPI.addDynamicRegistration(ImmersiveWeathering.MOD_ID, ModItems::registerLeafPilesItems, BuiltInRegistries.ITEM);
        BlockSetAPI.addDynamicRegistration(ImmersiveWeathering.MOD_ID, ModItems::registerBark, BuiltInRegistries.ITEM);
    }

    public static <T extends Item> Supplier<T> regItem(String name, Function<Item.Properties, T> factory,
                                                       Item.Properties properties) {
        return RegHelper.registerItem(ImmersiveWeathering.res(name), factory, properties);
    }

    public static <T extends Item> Supplier<T> regBlockItem(String name, Function<Item.Properties, T> factory,
                                                            Item.Properties properties) {
        return RegHelper.registerBlockItem(ImmersiveWeathering.res(name), factory, properties);
    }

    //helpers

    private static Supplier<BlockItem> regLeafPile(String name, Supplier<LeafPileBlock> oakLeafPile) {
        return regBlockItem(name, p -> new LeafPileBlockItem(oakLeafPile.get(), p), new Item.Properties());
    }

    //icicle

    public static final Supplier<BlockItem> ICICLE = regBlockItem("icicle", p -> new IcicleItem(
            ModBlocks.ICICLE.get(), p), new Item.Properties().food(ModFoods.ICICLE, ModFoods.ICICLE_CONSUMABLE));

    //leaf pile
    public static final Map<LeavesType, BlockItem> LEAF_PILES = new LinkedHashMap<>();
    public static final Supplier<BlockItem> AZALEA_FLOWER_PILE = regLeafPile("azalea_flower_pile", ModBlocks.AZALEA_FLOWER_PILE);

    //bricks

    public static final Supplier<Item> STONE_BRICK = regItem("stone_brick", p -> new Item(p), new Item.Properties());
    public static final Supplier<Item> PRISMARINE_BRICK = regItem("prismarine_brick", p -> new Item(p), new Item.Properties());
    public static final Supplier<Item> END_STONE_BRICK = regItem("end_stone_brick", p -> new Item(p), new Item.Properties());
    public static final Supplier<Item> BLACKSTONE_BRICK = regItem("blackstone_brick", p -> new Item(p), new Item.Properties());
    public static final Supplier<Item> DEEPSLATE_BRICK = regItem("deepslate_brick", p -> new Item(p), new Item.Properties());
    public static final Supplier<Item> DEEPSLATE_TILE = regItem("deepslate_tile", p -> new Item(p), new Item.Properties());
    public static final Supplier<Item> MORTAR = regItem("mortar", p -> new Item(p), new Item.Properties());

    //flowers

    public static final Supplier<Item> AZALEA_FLOWERS = regItem("azalea_flowers", p -> new AzaleaFlowersItem(p), new Item.Properties().food(ModFoods.AZALEA_FLOWER, ModFoods.AZALEA_FLOWER_CONSUMABLE));

    public static final Supplier<Item> FLOWER_CROWN = regItem("flower_crown", FlowerCrownItem::new, new Item.Properties());

    public static final Supplier<Item> MOSS_CLUMP = regItem("moss_clump", p -> new MossClumpItem(ModBlocks.MOSS.get(), p), new Item.Properties().food(ModFoods.MOSS_CLUMP, ModFoods.MOSS_CLUMP_CONSUMABLE)
            .overrideDescription("block.immersive_weathering.moss"));

    public static final Supplier<Item> GOLDEN_MOSS_CLUMP = regItem("golden_moss_clump", p -> new Item(p), new Item.Properties().food(ModFoods.GOLDEN_MOSS_CLUMP, ModFoods.GOLDEN_MOSS_CLUMP_CONSUMABLE));

    public static final Supplier<Item> ENCHANTED_GOLDEN_MOSS_CLUMP = regItem("enchanted_golden_moss_clump", p -> new EnchantedGoldenMossClumpItem(p), new Item.Properties()
                    .rarity(Rarity.EPIC).food(ModFoods.ENCHANTED_GOLDEN_MOSS_CLUMP, ModFoods.ENCHANTED_GOLDEN_MOSS_CLUMP_CONSUMABLE));

    //bark

    public static final Map<WoodType, Item> BARK = new LinkedHashMap<>();

    public static final Supplier<Item> TALLOW = regItem("tallow", p -> new HoneycombItem(p), new Item.Properties());

    public static final Supplier<Item> STEEL_WOOL = regItem("steel_wool", p -> new Item(p), new Item.Properties().durability(128));

    public static final Supplier<Item> ICE_SICKLE = regItem("ice_sickle", p -> new IceSickleItem(IcicleToolMaterial.INSTANCE, 5, -1f,
                    p), new Item.Properties().food(ModFoods.ICICLE, ModFoods.ICICLE_CONSUMABLE));

    public static final Supplier<Item> THIN_ICE_ITEM = regBlockItem("thin_ice", p -> new ThinIceItem(ModBlocks.THIN_ICE.get(), p), new Item.Properties());

    public static final Supplier<Item> FROST_ITEM = regBlockItem("frost", p -> new FrostItem(ModBlocks.FROST.get(), p), new Item.Properties());

    public static final Supplier<Item> FIRE = regItem("fire", p -> new BlockItem(Blocks.FIRE, p), new Item.Properties().stacksTo(1)
            .overrideDescription("block.minecraft.fire"));
    public static final Supplier<Item> SOUL_FIRE = regItem("soul_fire", p -> new BlockItem(Blocks.SOUL_FIRE, p), new Item.Properties().stacksTo(1)
            .overrideDescription("block.minecraft.soul_fire"));


    private static void registerBark(Registrator<Item> event) {
        for (WoodType type : WoodTypeRegistry.INSTANCE) {
            String name = !type.canBurn() ? type.getVariantId("scales", false) : type.getVariantId("bark", false);
            Identifier id = ImmersiveWeathering.res(name);

            Item item = new WoodBasedItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), type);
            event.register(id, item);
            BARK.put(type, item);
            type.addChild("immersive_weathering:bark", item);
        }
    }

    private static void registerLeafPilesItems(Registrator<Item> event) {
        for (LeavesType type : LeavesTypeRegistry.INSTANCE) {
            var b = ModBlocks.LEAF_PILES.get(type);
            if (b == null) continue;
            Identifier id = Utils.getID(b);
            BlockItem i = new LeafPileBlockItem(b, new Item.Properties().useBlockDescriptionPrefix()
                    .setId(ResourceKey.create(Registries.ITEM, id)));
            event.register(id, i);
            LEAF_PILES.put(type, i);
        }
    }
}
