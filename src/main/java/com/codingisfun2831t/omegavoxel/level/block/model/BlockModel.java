package com.codingisfun2831t.omegavoxel.level.block.model;

import com.codingisfun2831t.omegavoxel.Face;
import com.codingisfun2831t.omegavoxel.assets.Textures;
import com.codingisfun2831t.omegavoxel.assets.data.Registries;
import com.codingisfun2831t.omegavoxel.assets.data.RegistryKey;
import com.codingisfun2831t.omegavoxel.level.Level;
import com.codingisfun2831t.omegavoxel.rendering.Renderer;

import java.util.*;

public class BlockModel {
    private Map<String, String> textures = new HashMap<>();
    private Map<String, Integer> textureIDs = null;
    private List<Cube> cubes = new ArrayList<>();
    private Textures.Atlas atlas = null;

    public BlockModel(Registries regs, RegistryKey<BlockModelDef> def) {
        loadFrom(regs, def);
    }

    private void remapFace(CubeFace face) {
        if (face == null) return;
        String key = face.texture().startsWith("#") ? face.texture().substring(1) : face.texture();
        int tex = textureIDs.get(key);

        int u = (tex % atlas.getAtlasSize()) * 16;
        int v = (tex / atlas.getAtlasSize()) * 16;
        int u0 = u + face.uv().u0();
        int v0 = v + face.uv().v1();
        int u1 = u + face.uv().u1();
        int v1 = v + face.uv().v0();

        face.uv().set(u0, v0, u1, v1);
    }

    private void remapFaces(CubeFaces faces) {
        remapFace(faces.north());
        remapFace(faces.east());
        remapFace(faces.south());
        remapFace(faces.west());
        remapFace(faces.up());
        remapFace(faces.down());
    }

    private void loadFrom(Registries regs, RegistryKey<BlockModelDef> reg) {
        BlockModelDef def = regs.BLOCKMODELS.get(reg);
        if (def == null) return;

        if (def.parent() != null && reg.hashCode() != def.parent().hashCode()) {
            loadFrom(regs, def.parent());
        }

        if (def.textures() != null) {
            for (String key : def.textures().keySet()) {
                textures.put(key, def.textures().get(key));
            }
        }

        if (def.elements() != null) {
            for (Cube cube : def.elements()) {
                Cube updated = cube.copy();
                cubes.add(updated);
            }
        }
    }

    public Map<String, String> getTextures() {
        return Collections.unmodifiableMap(textures);
    }
    public int getTexture(String str) {
        String key = str.startsWith("#") ? str.substring(1) : str;
        return textureIDs.get(key);
    }

    public List<Cube> getCubes() {
        return Collections.unmodifiableList(cubes);
    }

    public void setAtlas(Textures.Atlas atlas) {
        if (textureIDs != null) return;

        this.atlas = atlas;
        textureIDs = new HashMap<>();
        for (Map.Entry<String, String> entry : textures.entrySet()) {
            textureIDs.put(entry.getKey(), atlas.put(entry.getValue()));
        }

        for (Cube c : cubes) {
            remapFaces(c.faces());
        }
    }
}
