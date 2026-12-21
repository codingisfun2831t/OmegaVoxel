package com.codingisfun2831t.omegavoxel.model;

import com.codingisfun2831t.omegavoxel.Camera;
import com.codingisfun2831t.omegavoxel.assets.Textures;
import com.codingisfun2831t.omegavoxel.rendering.IMRenderer;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

public class ModelBase {
    public static ModelHuman human;

    protected final List<ModelPart> parts = new ArrayList<>();

    public float yawRotation = 0.0f;

    public void render(Camera c, float x, float y, float z) {
        for (ModelPart part : parts) {
            part.render(c, x, y, z, yawRotation);
        }
    }

    protected void part(ModelPart part) {
        parts.add(part);
    }

    public static void setupModels(Textures textures) {
        human = new ModelHuman(textures);
    }
}