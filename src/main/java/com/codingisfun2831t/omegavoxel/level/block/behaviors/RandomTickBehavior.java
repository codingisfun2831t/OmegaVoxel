package com.codingisfun2831t.omegavoxel.level.block.behaviors;

import com.codingisfun2831t.omegavoxel.level.Level;
import com.codingisfun2831t.omegavoxel.level.block.BlockBehavior;
import com.codingisfun2831t.omegavoxel.level.block.BlockContext;
import com.codingisfun2831t.omegavoxel.ui.Color;

import java.util.Random;

public interface RandomTickBehavior extends BlockBehavior  {
    boolean tick(BlockContext ctx);
}
