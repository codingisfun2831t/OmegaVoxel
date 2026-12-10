package com.codingisfun2831t.omegavoxel.assets.data;

public record TagKey<T>(Identifier id) {
    public static <T> TagKey<T> of(String raw) {
        return new TagKey<>(Identifier.of(raw));
    }
}