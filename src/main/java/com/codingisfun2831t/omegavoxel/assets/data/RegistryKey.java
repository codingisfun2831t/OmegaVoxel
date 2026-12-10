package com.codingisfun2831t.omegavoxel.assets.data;

public record RegistryKey<T>(Identifier id) {
    public static <T> RegistryKey<T> of(String raw) {
        return new RegistryKey<>(Identifier.of(raw));
    }

    @Override public String toString() { return id.toString(); }
}
