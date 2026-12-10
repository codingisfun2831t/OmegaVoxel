package com.codingisfun2831t.omegavoxel.level.block;

import com.codingisfun2831t.omegavoxel.assets.data.RegistryKey;
import com.codingisfun2831t.omegavoxel.level.block.model.BlockModelDef;

import java.util.List;

public record BlockDef(
        boolean opaque,
        boolean hideFromInv,
        RegistryKey<BlockModelDef> model,
        List<BlockBehavior> behaviors
) {}

