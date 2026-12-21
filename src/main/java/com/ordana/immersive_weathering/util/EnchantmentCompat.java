package com.ordana.immersive_weathering.util;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * Gives the enchantment level of an entity from an enchantment key.
 *
 * The enchantments are data-driven: {@code Enchantments.X} is a {@link ResourceKey} and
 * {@link EnchantmentHelper#getEnchantmentLevel(Holder, LivingEntity)} takes a {@link Holder}. The helpers get the
 * holder from the registries of the level of the entity. Do not call them before the level loads.
 */
public final class EnchantmentCompat {
    private EnchantmentCompat() {}

    public static int getEnchantmentLevel(LivingEntity entity, ResourceKey<Enchantment> key) {
        Holder<Enchantment> holder = entity.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(key);
        return EnchantmentHelper.getEnchantmentLevel(holder, entity);
    }

    public static boolean hasFrostWalker(LivingEntity entity) {
        return getEnchantmentLevel(entity, Enchantments.FROST_WALKER) > 0;
    }
}
