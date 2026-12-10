package com.codingisfun2831t.omegavoxel.level.block.model;

import com.codingisfun2831t.omegavoxel.assets.data.RegistryKey;

import java.util.List;
import java.util.Map;

public record BlockModelDef(
        RegistryKey<BlockModelDef> parent,
        Map<String, String> textures,
        List<Cube> elements
) {
}
