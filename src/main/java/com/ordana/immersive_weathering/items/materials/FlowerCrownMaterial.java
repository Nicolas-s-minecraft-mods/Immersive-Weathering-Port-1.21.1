package com.ordana.immersive_weathering.items.materials;

import com.ordana.immersive_weathering.ImmersiveWeathering;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.EnumMap;
import java.util.Map;

/**
 * The armor material of the flower crown. The flower crown gives no protection and has no durability. The item tag
 * {@code immersive_weathering:repairs_flower_crown} holds the repair items.
 */
public final class FlowerCrownMaterial {

    public static final TagKey<Item> REPAIR_ITEMS = TagKey.create(Registries.ITEM, ImmersiveWeathering.res("repairs_flower_crown"));

    public static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, ImmersiveWeathering.res("flower"));

    public static final ArmorMaterial INSTANCE = new ArmorMaterial(0, defense(), 64, SoundEvents.ARMOR_EQUIP_LEATHER,
            0f, 0f, REPAIR_ITEMS, ASSET);

    private FlowerCrownMaterial() {
    }

    private static Map<ArmorType, Integer> defense() {
        Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
        for (ArmorType type : ArmorType.values()) map.put(type, 0);
        return map;
    }

    /**
     * Applies the flower crown material to the properties of a helmet with no durability.
     */
    public static Item.Properties apply(Item.Properties properties) {
        return properties.attributes(INSTANCE.createAttributes(ArmorType.HELMET))
                .enchantable(INSTANCE.enchantmentValue())
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
                        .setEquipSound(INSTANCE.equipSound()).setAsset(ASSET).build())
                .repairable(REPAIR_ITEMS);
    }
}
