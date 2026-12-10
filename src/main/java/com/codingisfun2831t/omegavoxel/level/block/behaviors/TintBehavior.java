package com.codingisfun2831t.omegavoxel.level.block.behaviors;

import com.codingisfun2831t.omegavoxel.level.block.BlockBehavior;
import com.codingisfun2831t.omegavoxel.ui.Color;

public interface TintBehavior extends BlockBehavior  {
    Color getTint(int index);
}
