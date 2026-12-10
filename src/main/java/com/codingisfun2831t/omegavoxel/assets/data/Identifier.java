package com.codingisfun2831t.omegavoxel.assets.data;

public record Identifier(String namespace, String path) {
    public static Identifier of(String raw) {
        String[] parts = raw.split(":", 2);
        return parts.length == 2 ? new Identifier(parts[0], parts[1]) : new Identifier("omegavoxel", parts[0]);
    }
    @Override public String toString() { return namespace + ":" + path; }
}