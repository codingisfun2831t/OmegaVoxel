package com.codingisfun2831t.omegavoxel.level.chunk;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class ChunkUpdates {
    public static final int CURRENT_VERSION = 1;
    public static record ChunkUpdate(Map<String, String> blockMappings) {

    }

    private static ChunkUpdate[] updates = new ChunkUpdate[] {
            new ChunkUpdate(Map.of(
                    "omegavoxel:log", "omegavoxel:oak_log"
            ))
    };

    public static ChunkUpdate updateFor(int version) {
        if (version == CURRENT_VERSION) return null;

        ChunkUpdate instance=  new ChunkUpdate(new HashMap<>());
        for (int i = version; i < CURRENT_VERSION; i++) {
            ChunkUpdate update = updates[i];
            instance.blockMappings.putAll(update.blockMappings);
        }

        return instance;
    }
}
