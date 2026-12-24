package com.ordana.immersive_weathering.neoforge;

import com.ordana.immersive_weathering.items.FlowerCrownItem;
import com.ordana.immersive_weathering.reg.ModItems;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.jspecify.annotations.Nullable;

/**
 * Client registrations that use the NeoForge API.
 */
public final class ImmersiveWeatheringNeoForgeClient {

    private ImmersiveWeatheringNeoForgeClient() {
    }

    /**
     * Gives the special flower crowns their equipment texture. The texture depends on the name of the item stack.
     */
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public @Nullable Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
                                                        EquipmentClientInfo.Layer layer, Identifier defaultTexture) {
                return FlowerCrownItem.getModelTexture(stack);
            }
        }, ModItems.FLOWER_CROWN.get());
    }
}
