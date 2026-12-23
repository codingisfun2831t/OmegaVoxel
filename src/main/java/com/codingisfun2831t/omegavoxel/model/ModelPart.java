package com.codingisfun2831t.omegavoxel.model;

import com.codingisfun2831t.omegavoxel.Camera;
import com.codingisfun2831t.omegavoxel.assets.Textures;
import com.codingisfun2831t.omegavoxel.rendering.FogInfo;
import com.codingisfun2831t.omegavoxel.rendering.ShaderProgram;
import com.codingisfun2831t.omegavoxel.rendering.VBO;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

public class ModelPart {
    private static ShaderProgram shaders;

    public final float x;
    public final float y;
    public final float z;

    private float pivotX = 0.0f;
    private float pivotY = 0.0f;
    private float pivotZ = 0.0f;
    private boolean doRotation = false;

    private float rotationPitch = 0.0f;

    public final int width;
    public final int height;
    public final int depth;

    public final int u;
    public final int v;

    private String tex;
    private VBO vbo;

    public ModelPart(Textures textures, float x, float y, float z, int width, int height, int depth, int u, int v, String tex) {
        this.x = x / 16f;
        this.y = y / 16f;
        this.z = z / 16f;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.u = u;
        this.v = v;
        this.tex = tex;
        this.vbo = new VBO(64);
        this.vbo.useTextures(textures);
        build();
    }

    public ModelPart pivot(float pivotX, float pivotY, float pivotZ) {
        this.pivotX = pivotX / 16f;
        this.pivotY = pivotY / 16f;
        this.pivotZ = pivotZ / 16f;
        doRotation = true;
        return this;
    }

    public ModelPart pitch(float pitch) {
        this.rotationPitch = pitch;
        return this;
    }

    private void build() {
        vbo.start(GL11.GL_TRIANGLES);
        vbo.c(255, 255, 255, 255);
        vbo.bind(tex);

        float w = (float) width / 16;
        float h = (float) height / 16;
        float d = (float) depth / 16;

        float x0 = -w / 2;
        float y0 = 0;
        float z0 = -d / 2;
        float x1 = w / 2;
        float y1 = h;
        float z1 = d / 2;

        int tu0 = u + depth + width;
        int tu1 = u + depth;
        int tv0 = v;
        int tv1 = v + depth;

        int bu0 = u + depth + width * 2;
        int bu1 = u + depth + width;
        int bv0 = v;
        int bv1 = v + depth;

        int ru0 = u + depth;
        int ru1 = u;
        int rv0 = v + depth;
        int rv1 = v + depth + height;

        int fu0 = u + depth + width;
        int fu1 = u + depth;
        int fv0 = v + depth;
        int fv1 = v + depth + height;

        int lu0 = u + depth + width + depth;
        int lu1 = u + depth + width;
        int lv0 = v + depth;
        int lv1 = v + depth + height;

        int bau0 = u + depth * 2 + width * 2;
        int bau1 = u + depth * 2 + width;
        int bav0 = v + depth;
        int bav1 = v + depth + height;

        // FRONT
        vbo.quadxyzuv(
                x0, y0, z1, fu0, fv1,
                x1, y0, z1, fu1, fv1,
                x1, y1, z1, fu1, fv0,
                x0, y1, z1, fu0, fv0);

        // BACK
        vbo.quadxyzuv(
                x1, y0, z0, bau0, bav1,
                x0, y0, z0, bau1, bav1,
                x0, y1, z0, bau1, bav0,
                x1, y1, z0, bau0, bav0);

        // TOP
        vbo.quadxyzuv(
                x0, y1, z1, tu0, tv1,
                x1, y1, z1, tu1, tv1,
                x1, y1, z0, tu1, tv0,
                x0, y1, z0, tu0, tv0);

        // BOTTOM
        vbo.quadxyzuv(
                x0, y0, z0, bu0, bv1,
                x1, y0, z0, bu1, bv1,
                x1, y0, z1, bu1, bv0,
                x0, y0, z1, bu0, bv0);

        // RIGHT
        vbo.quadxyzuv(
                x1, y0, z1, ru0, rv1,
                x1, y0, z0, ru1, rv1,
                x1, y1, z0, ru1, rv0,
                x1, y1, z1, ru0, rv0);

        // LEFT
        vbo.quadxyzuv(
                x0, y0, z0, lu0, lv1,
                x0, y0, z1, lu1, lv1,
                x0, y1, z1, lu1, lv0,
                x0, y1, z0, lu0, lv0);

        vbo.end();
    }

    public void render(Camera c, FogInfo fog, float x, float y, float z, float yaw) {

        Matrix4f model = new Matrix4f()
                .translate(x, y, z)
                .rotateY((float) Math.toRadians(-yaw))

                .translate(pivotX, pivotY, pivotZ)
                .rotateX((float) Math.toRadians(rotationPitch))
                .translate(-pivotX, -pivotY, -pivotZ)

                .translate(this.x, this.y, this.z);

        // projection * view
        Matrix4f projView = new Matrix4f(c.projection)
                .mul(c.view);

        shaders.bind();
        shaders.setUniform("uProjView", projView);
        shaders.setUniform("uModel", model);
        shaders.setUniform("uTexture", 0);
        shaders.setUniform("uCameraPos", c.position);
        System.out.println(fog.fogStart() + " " + fog.fogEnd());
        shaders.setUniform("uFogStart", fog.fogStart());
        shaders.setUniform("uFogEnd", fog.fogEnd());
        shaders.setUniform("uFogColor", new Vector3f(fog.fogRed(), fog.fogGreen(), fog.fogBlue()));
        vbo.bind(tex);

        vbo.draw();

        shaders.unbind();
    }

    public static void compileShaders() {
        shaders = new ShaderProgram("world");
    }
}
