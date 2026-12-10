package com.codingisfun2831t.omegavoxel.level.block.model;

public record CubeFaces(CubeFace north, CubeFace east, CubeFace south, CubeFace west, CubeFace up, CubeFace down) {
    public CubeFaces copy() {
        return new CubeFaces(
                north.copy(),
                east.copy(),
                south.copy(),
                west.copy(),
                up.copy(),
                down.copy()
        );
    }
}
