package com.codingisfun2831t.omegavoxel.level.block;

import com.codingisfun2831t.omegavoxel.assets.data.Registries;
import com.codingisfun2831t.omegavoxel.assets.data.Registry;
import com.codingisfun2831t.omegavoxel.assets.data.RegistryKey;
import com.codingisfun2831t.omegavoxel.level.block.behaviors.FallingBlockBehavior;
import com.codingisfun2831t.omegavoxel.level.block.behaviors.GrassBehavior;
import com.codingisfun2831t.omegavoxel.level.block.behaviors.SingleTint;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

public class BlockBehaviorRegistry {
    @FunctionalInterface
    public interface BehaviorFactory {
        BlockBehavior create(JsonObject json, Gson gson);
    }

    public static void registerBehavior(Registries regs, RegistryKey<BehaviorFactory> type, Class<? extends BlockBehavior> clazz) {
        regs.BLOCKBEHAVIORS.register(type, (json, gson) -> gson.fromJson(json, clazz));
    }

    public static void registerBehaviors(Registries regs) {
        registerBehavior(regs, RegistryKey.of("singletint"), SingleTint.class);
        registerBehavior(regs, RegistryKey.of("grassbehavior"), GrassBehavior.class);
        registerBehavior(regs, RegistryKey.of("falling_block_behavior"), FallingBlockBehavior.class);
    }

    public static BlockBehavior parse(Registries regs, JsonObject json, Gson gson) {
        RegistryKey<BehaviorFactory> type = RegistryKey.of(json.get("type").getAsString());
        BehaviorFactory factory = regs.BLOCKBEHAVIORS.get(type);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown behavior type: " + type);
        }
        return factory.create(json, gson);
    }
}
