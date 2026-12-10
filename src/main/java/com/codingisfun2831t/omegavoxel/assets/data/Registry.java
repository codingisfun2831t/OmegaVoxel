package com.codingisfun2831t.omegavoxel.assets.data;

import org.jetbrains.annotations.Nullable;

import java.util.*;

public class Registry<T> {
    private final List<T> byId = new ArrayList<>();
    private final List<RegistryKey<T>> idToKey = new ArrayList<>();
    private final Map<RegistryKey<T>, Integer> keyToId = new HashMap<>();
    private final Map<TagKey<T>, Set<Integer>> tags = new HashMap<>();
    public final String name;
    public final Class<T> clazz;

    public Registry(String name, Class<T> clazz) {
        this.name = name;
        this.clazz = clazz;
    }

    // Register a new entry (or overwrite an existing one during hot-reload)
    public RegistryKey<T> register(RegistryKey<T> key, T value) {
        Integer existingId = keyToId.get(key);
        if (existingId != null) {
            byId.set(existingId, value); // Hot-reload update in place!
            return key;
        }
        int newId = byId.size();
        byId.add(value);
        idToKey.add(key);
        keyToId.put(key, newId);
        return key;
    }

    // Fast O(1) lookup for chunks & meshers (by numeric ID)
    public T get(int rawId) {
        return byId.get(rawId);
    }

    // Safe lookup by key
    public @Nullable T get(RegistryKey<T> key) {
        Integer id = keyToId.get(key);
        return id != null ? byId.get(id) : null;
    }

    public int getId(RegistryKey<T> key) {
        return keyToId.getOrDefault(key, -1);
    }

    public RegistryKey<T> getKey(int rawId) {
        return idToKey.get(rawId);
    }

    public void addToTag(TagKey<T> tag, Collection<RegistryKey<T>> entries) {
        Set<Integer> ids;
        if (tags.containsKey(tag)) {
            ids = tags.get(tag);
        } else {
            ids = new HashSet<>();
            tags.put(tag, ids);
        }

        for (RegistryKey<T> entry : entries) {
            int id = getId(entry);
            if (id != -1) ids.add(id);
        }
    }

    public boolean hasTag(int rawId, TagKey<T> tag) {
        return tags.getOrDefault(tag, Set.of()).contains(rawId);
    }

    public int countEntries() { return byId.size(); }
    public int countTags() { return tags.size(); }

    public boolean containsEntry(RegistryKey<T> key) {
        return keyToId.containsKey(key);
    }

    public List<RegistryKey<T>> getEntries() {
        return Collections.unmodifiableList(idToKey);
    }
}
