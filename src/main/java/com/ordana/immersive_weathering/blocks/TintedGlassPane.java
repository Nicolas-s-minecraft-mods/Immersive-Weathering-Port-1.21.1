package com.ordana.immersive_weathering.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;

public class TintedGlassPane extends IronBarsBlock {
  public TintedGlassPane(Properties properties) {
    super(properties);
  }

  @Override
  protected boolean propagatesSkylightDown(BlockState state) {
    return false;
  }

  @Override
  protected int getLightDampening(BlockState state) {
    return 15;
  }
}
