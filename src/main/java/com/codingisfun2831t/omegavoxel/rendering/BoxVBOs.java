package com.codingisfun2831t.omegavoxel.rendering;

import com.codingisfun2831t.omegavoxel.Camera;
import com.codingisfun2831t.omegavoxel.assets.Texture;
import com.codingisfun2831t.omegavoxel.ui.Color;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

public class BoxVBOs {

    public record Box(float width, float height, float depth) {}

    public static final Box UNIT_BOX = new Box(1, 1, 1);

    private static Map<Box, VBO> vbos = new HashMap<>();

    private static VBO get(Box box) {
        return vbos.computeIfAbsent(box, k -> {
            return genVBO(box);
        });
    }

    private static VBO genVBO(Box box) {
        VBO vbo = new VBO(24);
        float e = 0.002f;

        float x0 = -e;
        float y0 = -e;
        float z0 = -e;
        float x1 = box.width + e;
        float y1 = box.height + e;
        float z1 = box.depth + e;

        vbo.bind((Texture) null);

        vbo.start(GL11.GL_LINES);

        vbo.v(x0, y0, z0);
        vbo.v(x1, y0, z0);

        vbo.v(x1, y0, z0);
        vbo.v(x1, y1, z0);

        vbo.v(x1, y1, z0);
        vbo.v(x0, y1, z0);

        vbo.v(x0, y1, z0);
        vbo.v(x0, y0, z0);

        vbo.v(x0, y0, z1);
        vbo.v(x1, y0, z1);

        vbo.v(x1, y0, z1);
        vbo.v(x1, y1, z1);

        vbo.v(x1, y1, z1);
        vbo.v(x0, y1, z1);

        vbo.v(x0, y1, z1);
        vbo.v(x0, y0, z1);

        vbo.v(x0, y0, z0);
        vbo.v(x0, y0, z1);

        vbo.v(x1, y0, z0);
        vbo.v(x1, y0, z1);

        vbo.v(x1, y1, z0);
        vbo.v(x1, y1, z1);

        vbo.v(x0, y1, z0);
        vbo.v(x0, y1, z1);

        vbo.end();

        return vbo;
    }

    private static ShaderProgram shaders;
    private static final Matrix4f projView = new Matrix4f();

    public static void render(Box box, float x, float y, float z, Camera cam, Color c) {
        if (shaders == null) shaders = new ShaderProgram("/shaders/box.vert", "/shaders/box.frag");
        shaders.bind();

        projView.set(cam.projection).mul(cam.view);
        shaders.setUniform("uProjView", projView);
        shaders.setUniform("uOffset", new Vector3f(x, y, z));
        shaders.setUniform("uColor", c.vec4f());

        GL11.glDepthMask(false);

        GL11.glLineWidth(2.0f);
        VBO vbo = get(box);
        vbo.draw();
        shaders.unbind();
        GL11.glDepthMask(true);
    }

    public static void destroy() {
        for (VBO vbo : vbos.values()) {
            vbo.destroy();
        }
    }
}
