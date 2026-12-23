package com.codingisfun2831t.omegavoxel.level.block.behaviors;

import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.level.block.BlockBehavior;
import com.codingisfun2831t.omegavoxel.level.block.BlockContext;

public interface PlacedBehavior extends BlockBehavior  {
    boolean onPlaced(BlockContext ctx);
}
