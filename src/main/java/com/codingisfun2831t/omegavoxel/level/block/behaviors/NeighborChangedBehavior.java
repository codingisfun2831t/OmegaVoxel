package com.codingisfun2831t.omegavoxel.level.block.behaviors;

import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.level.block.BlockBehavior;
import com.codingisfun2831t.omegavoxel.level.block.BlockContext;

public interface NeighborChangedBehavior extends BlockBehavior  {
    boolean neighborChanged(BlockContext ctx, int nx, int ny, int nz, Block old, Block newBlock);
}
