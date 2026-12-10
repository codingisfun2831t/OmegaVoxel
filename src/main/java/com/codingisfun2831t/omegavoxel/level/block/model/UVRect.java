package com.codingisfun2831t.omegavoxel.level.block.model;

import java.util.Objects;

public final class UVRect {
    private int u0;
    private int v0;
    private int u1;
    private int v1;

    public UVRect(int u0, int v0, int u1, int v1) {
        this.u0 = u0;
        this.v0 = v0;
        this.u1 = u1;
        this.v1 = v1;
    }

    public UVRect copy() {
        return new UVRect(u0, v0, u1, v1);
    }

    public int u0() {
        return u0;
    }

    public int v0() {
        return v0;
    }

    public int u1() {
        return u1;
    }

    public int v1() {
        return v1;
    }

    public void set(int u0, int v0, int u1, int v1) {
        this.u0 = u0;
        this.v0 = v0;
        this.u1 = u1;
        this.v1 = v1;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (UVRect) obj;
        return this.u0 == that.u0 &&
                this.v0 == that.v0 &&
                this.u1 == that.u1 &&
                this.v1 == that.v1;
    }

    @Override
    public int hashCode() {
        return Objects.hash(u0, v0, u1, v1);
    }

    @Override
    public String toString() {
        return "UVRect[" +
                "u0=" + u0 + ", " +
                "v0=" + v0 + ", " +
                "u1=" + u1 + ", " +
                "v1=" + v1 + ']';
    }

}
