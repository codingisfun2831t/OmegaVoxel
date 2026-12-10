package com.codingisfun2831t.omegavoxel.level.block.model;

public record CubeFace(UVRect uv, String texture, String cullface, Integer tintindex) {
    public CubeFace copy() {
        return new CubeFace(uv.copy(), texture, cullface, tintindex);
    }
    public int getTintIndex() {
        return tintindex != null ? tintindex : -1;
    }
}
