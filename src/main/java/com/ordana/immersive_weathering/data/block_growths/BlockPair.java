package com.ordana.immersive_weathering.data.block_growths;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ordana.immersive_weathering.util.StrOpt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * A pair of two block states, for example the two halves of a tall grass.
 */
public class BlockPair extends Pair<BlockState, BlockState> {

    private static final Codec<BlockState> BLOCK_STATE_CODEC = BlockState.CODEC;

    public static final Codec<BlockPair> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
            BLOCK_STATE_CODEC.fieldOf("block").forGetter(Pair::getFirst),
            StrOpt.of(BLOCK_STATE_CODEC,"above_block").forGetter(p -> Optional.ofNullable(p.getSecond()))
    ).apply(instance, (f, s) -> new BlockPair(f, s.orElse(null))));


    public BlockPair(@NotNull BlockState first, @Nullable BlockState second) {
        super(first, second);
    }

    public static BlockPair of(@NotNull final BlockState first,@Nullable final BlockState second) {
        return new BlockPair(first, second);
    }

    public static BlockPair of(@NotNull final BlockState first) {
        return of(first, null);
    }

    public static BlockPair of(@NotNull final Block first) {
        return of(first.defaultBlockState(), null);
    }

    public boolean isDouble(){
        return this.getSecond()!=null;
    }
}
