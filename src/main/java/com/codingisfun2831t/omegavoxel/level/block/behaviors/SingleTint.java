package com.codingisfun2831t.omegavoxel.level.block.behaviors;

import com.codingisfun2831t.omegavoxel.ui.Color;

public record SingleTint(Color color) implements TintBehavior {
    @Override
    public Color getTint(int index) {
        return color;
    }
}
