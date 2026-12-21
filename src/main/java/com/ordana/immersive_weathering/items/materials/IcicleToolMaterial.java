package com.ordana.immersive_weathering.items.materials;

import com.ordana.immersive_weathering.ImmersiveWeathering;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/**
 * The tool material of the ice sickle. The item tag {@code immersive_weathering:repairs_ice_sickle} holds the
 * repair items.
 */
public final class IcicleToolMaterial {

    public static final TagKey<Item> REPAIR_ITEMS = TagKey.create(Registries.ITEM, ImmersiveWeathering.res("repairs_ice_sickle"));

    public static final ToolMaterial INSTANCE = new ToolMaterial(
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, 3, 8f, 1f, 10, REPAIR_ITEMS);

    private IcicleToolMaterial() {
    }
}
