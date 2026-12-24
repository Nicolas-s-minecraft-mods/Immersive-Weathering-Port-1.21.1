package com.ordana.immersive_weathering.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.ordana.immersive_weathering.reg.VanillaBlockReplacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.Function;

/**
 * Replaces the factory of some vanilla blocks with the factory of a weathering block. See
 * {@link VanillaBlockReplacements}.
 */
@Mixin(Blocks.class)
public abstract class BlocksMixin {

    @WrapMethod(method = "register(Lnet/minecraft/resources/ResourceKey;Ljava/util/function/Function;Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;")
    private static Block iw$replaceVanillaBlock(ResourceKey<Block> id, Function<BlockBehaviour.Properties, Block> factory,
                                                BlockBehaviour.Properties properties, Operation<Block> original) {
        Function<BlockBehaviour.Properties, Block> replacement = VanillaBlockReplacements.get(id.identifier().getPath());
        return original.call(id, replacement != null ? replacement : factory, properties);
    }
}
