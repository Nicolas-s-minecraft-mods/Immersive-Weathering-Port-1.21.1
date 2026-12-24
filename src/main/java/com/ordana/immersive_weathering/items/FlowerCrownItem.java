package com.ordana.immersive_weathering.items;

import com.ordana.immersive_weathering.reg.ModParticles;
import net.minecraft.util.Util;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import com.ordana.immersive_weathering.ImmersiveWeathering;
import com.ordana.immersive_weathering.items.materials.FlowerCrownMaterial;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

public class FlowerCrownItem extends Item {

    public FlowerCrownItem(Properties properties) {
        super(FlowerCrownMaterial.apply(properties));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (slot == EquipmentSlot.HEAD && level.getRandom().nextFloat() < 0.05) {
            Vec3 v = entity.getViewVector(1).scale(entity.isSwimming() ? 1.8 : -0.15f);
            level.sendParticles(getParticle(stack),
                    v.x + entity.getRandomX(0.675D),
                    v.y + entity.getY() + entity.getEyeHeight() + 0.15D,
                    v.z + entity.getRandomZ(0.675D), 1, 0, 0, 0, 0);
        }
        super.inventoryTick(stack, level, entity, slot);
    }

    /**
     * Gives the equipment texture of a special flower crown, or null for the default texture.
     */
    @Nullable
    public static Identifier getModelTexture(ItemStack stack) {
        if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
            var name = stack.getHoverName().getString();
            var m = SUPPORTERS_LIST.get(name.toLowerCase(Locale.ROOT));
            if (m != null) return m.textureLocation;
        }
        return null;
    }

    public static SimpleParticleType getParticle(ItemStack stack) {
        var type = getSpecialType(stack);
        if (type != null) return type.particle.get();
        return ModParticles.AZALEA_FLOWER.get();
    }

    public static float getItemTextureIndex(ItemStack stack) {
        var type = getSpecialType(stack);
        if (type != null) return type.itemModelIndex;
        return 0f;
    }


    @Nullable
    public static SpecialType getSpecialType(ItemStack stack) {
        if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
            var name = stack.getHoverName().getString();
            return SUPPORTERS_LIST.get(name.toLowerCase(Locale.ROOT));
        }
        return null;
    }

    //pair of item name, entity model texture location and item model index
    //KEEP THESE LOWERCASE
    private static final Map<String, SpecialType> SUPPORTERS_LIST = Util.make(() -> {
        Map<String, SpecialType> map = new HashMap<>();
        //dev and gift crowns
        map.put("ordana", new SpecialType(texture("bee"),
                0.10f, ModParticles.FLOWER_BEE));
        map.put("bee", new SpecialType(texture("bee"),
                0.10f, ModParticles.FLOWER_BEE));
        map.put("mehvahdjukaar", new SpecialType(texture("jar"),
                0.11f, ModParticles.FLOWER_JAR));
        map.put("jar", new SpecialType(texture("jar"),
                0.11f, ModParticles.FLOWER_JAR));
        map.put("bob", new SpecialType(texture("bob"),
                0.12f, ModParticles.FLOWER_BOB));
        map.put("bobisnotaperson", new SpecialType(texture("bob"),
                0.12f, ModParticles.FLOWER_BOB));
        /*
        put("key", new SpecialType(texture("key"),
                0.12f, ModParticles.FLOWER_KEY));
        put("keybounce", new SpecialType(texture("key"),
                0.12f, ModParticles.FLOWER_KEY));
        put("keyb0unce", new SpecialType(texture("key"),
                0.12f, ModParticles.FLOWER_KEY));
         */

        map.put("asexual", new SpecialType(texture("ace"),
                0.200f, ModParticles.FLOWER_ACE));
        map.put("ace", new SpecialType(texture("ace"),
                0.200f, ModParticles.FLOWER_ACE));
        map.put("aromantic", new SpecialType(texture("aro"),
                0.201f, ModParticles.FLOWER_ARO));
        map.put("aro", new SpecialType(texture("aro"),
                0.201f, ModParticles.FLOWER_ARO));
        map.put("bisexual", new SpecialType(texture("bi"),
                0.202f, ModParticles.FLOWER_BI));
        map.put("bi", new SpecialType(texture("bi"),
                0.202f, ModParticles.FLOWER_BI));
        map.put("non-binary", new SpecialType(texture("enby"),
                0.203f, ModParticles.FLOWER_ENBY));
        map.put("nb", new SpecialType(texture("enby"),
                0.203f, ModParticles.FLOWER_ENBY));
        map.put("enby", new SpecialType(texture("enby"),
                0.203f, ModParticles.FLOWER_ENBY));
        map.put("gay", new SpecialType(texture("gay"),
                0.204f, ModParticles.FLOWER_GAY));
        map.put("mlm", new SpecialType(texture("gay"),
                0.204f, ModParticles.FLOWER_GAY));
        map.put("lesbian", new SpecialType(texture("lesbian"),
                0.205f, ModParticles.FLOWER_LESBIAN));
        map.put("wlw", new SpecialType(texture("lesbian"),
                0.205f, ModParticles.FLOWER_LESBIAN));
        map.put("rainbow", new SpecialType(texture("rainbow"),
                0.206f, ModParticles.FLOWER_RAINBOW));
        map.put("pride", new SpecialType(texture("rainbow"),
                0.206f, ModParticles.FLOWER_RAINBOW));
        map.put("trans", new SpecialType(texture("trans"),
                0.207f, ModParticles.FLOWER_TRANS));
        map.put("transgender", new SpecialType(texture("trans"),
                0.207f, ModParticles.FLOWER_TRANS));
        map.put("pan", new SpecialType(texture("pan"),
                0.208f, ModParticles.FLOWER_PAN));
        map.put("pansexual", new SpecialType(texture("pan"),
                0.208f, ModParticles.FLOWER_PAN));
        map.put("intersex", new SpecialType(texture("intersex"),
                0.209f, ModParticles.FLOWER_INTERSEX));
        map.put("genderqueer", new SpecialType(texture("genderqueer"),
                0.210f, ModParticles.FLOWER_GENDERQUEER));
        map.put("genderfluid", new SpecialType(texture("fluid"),
                0.211f, ModParticles.FLOWER_FLUID));
        map.put("fluid", new SpecialType(texture("fluid"),
                0.211f, ModParticles.FLOWER_FLUID));

        //supporter crowns
        map.put("flax", new SpecialType(texture("flax"),
                0.30f, ModParticles.FLOWER_FLAX));
        map.put("neko", new SpecialType(texture("nekomaster"),
                0.31f, ModParticles.FLOWER_NEKOMASTER));
        map.put("nekomaster", new SpecialType(texture("nekomaster"),
                0.31f, ModParticles.FLOWER_NEKOMASTER));
        map.put("akashii", new SpecialType(texture("akashii"),
                0.32f, ModParticles.FLOWER_AKASHII));

        return map;
    });

    private static Identifier texture(String name) {
        return ImmersiveWeathering.res("textures/entity/equipment/humanoid/" + name + ".png");
    }

    public record SpecialType(Identifier textureLocation, float itemModelIndex,
                              Supplier<SimpleParticleType> particle) {
    }
}