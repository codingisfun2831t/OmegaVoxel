package com.codingisfun2831t.omegavoxel.level.block.model;

import com.codingisfun2831t.omegavoxel.Face;

import java.util.Objects;

public final class Cube {
    private Pos from;
    private Pos to;
    private CubeFaces faces;

    public Cube(Pos from, Pos to, CubeFaces faces) {
        this.from = from;
        this.to = to;
        this.faces = faces;
    }

    public Cube copy() {
        return new Cube(from.copy(), to.copy(), faces.copy());
    }

    public Pos from() {
        return from;
    }

    public Pos to() {
        return to;
    }

    public CubeFaces faces() {
        return faces;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Cube) obj;
        return Objects.equals(this.from, that.from) &&
                Objects.equals(this.to, that.to) &&
                Objects.equals(this.faces, that.faces);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, faces);
    }

    @Override
    public String toString() {
        return "Cube[" +
                "from=" + from + ", " +
                "to=" + to + ", " +
                "faces=" + faces + ']';
    }

    public CubeFace getFace(Face face) {
        return switch (face) {
            case Face.TOP -> faces.up();
            case Face.BOTTOM -> faces.down();
            case Face.LEFT -> faces.west();
            case Face.RIGHT -> faces.east();
            case Face.FRONT -> faces.south();
            case Face.BACK -> faces.north();
            default -> throw new IllegalArgumentException("Invalid face");
        };
    }
}
