package com.ordana.immersive_weathering.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import com.ordana.immersive_weathering.data.block_growths.BlockGrowthHandler;
import com.ordana.immersive_weathering.data.block_growths.TickSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    @Inject(method = "tickChunk",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"),
            slice = @Slice(
                    from = @At(
                            value = "CONSTANT",
                            args = "stringValue=randomTick"
                    )
            ),
            require = 1
    )
    private void IW_weatheringTick(LevelChunk chunk, int randomTickSpeed, CallbackInfo ci,
                                   @Local LevelChunkSection section, @Local BlockPos pos) {
        // Get the block state again, because its own random tick can change it.
        BlockState newState = section.getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);

        BlockGrowthHandler.tickBlock(TickSource.BLOCK_TICK, newState, (ServerLevel) (Object) this, pos);
    }

    @Inject(method = "tickChunk",
            require = 0,
            at = @At(value = "TAIL"))
    private void precipitationTick(LevelChunk levelChunk, int randomTickSpeed, CallbackInfo ci) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("ImmWeatheringExtraRandomTicks");
        BlockGrowthHandler.performSkyAccessTick((ServerLevel) (Object) this, levelChunk, randomTickSpeed);
        profiler.pop();
    }

}
