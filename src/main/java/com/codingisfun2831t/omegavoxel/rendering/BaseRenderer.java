package com.codingisfun2831t.omegavoxel.rendering;

import com.codingisfun2831t.omegavoxel.assets.Texture;
import com.codingisfun2831t.omegavoxel.assets.Textures;
import com.codingisfun2831t.omegavoxel.ui.Color;
import org.lwjgl.opengl.GL11;

public abstract class BaseRenderer {
    protected int colorPacked = 0xFFFFFFFF; // color (0xAABBGGRR)
    protected int primitive; // GL primitive

    // texture coords
    protected float u = 0.0f;
    protected float v = 0.0f;

    protected Texture boundTexture = null; // currently bound texture
    protected Textures texs; // textures for path lookup

    public abstract void start(int prim);

    public abstract void end();

    public abstract void c(int r, int g, int b, int a);

    /**
     * Set the vertex color (RGB, 0 to 255)
     */
    public void c(int r, int g, int b) {
        c(r, g, b, 255);
    }

    /**
     * Set the vertex color (Color class)
     */
    public void c(Color c) {
        this.c(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha());
    }

    public abstract void uv(float u, float v);

    /**
     * Set UV using int's, translated to floats using the bound texture.
     * Can't work if theres no bound texture!
     */
    public void uv(int u, int v) {
        if (boundTexture == null) {
            throw new RuntimeException("Can't base UV off texture size when there isn't one.");
        }
        uv((float) u / boundTexture.width(), (float) v / boundTexture.height());
    }

    public abstract void v(float x, float y, float z);

    /**
     * Add a vertex with a specfic UV.
     */
    public void vuv(float x, float y, float z, float u, float v) {
        uv(u, v);
        v(x, y, z);
    }

    /**
     * Add a vertex with a specfic UV (ints)
     */
    public void vuv(float x, float y, float z, int u, int v) {
        uv(u, v);
        v(x, y, z);
    }

    /**
     * Add a 2d vertex (Z = 0.0f).
     */
    public void v2d(float x, float y) {
        this.v(x, y, 0.0f);
    }

    /**
     * Add a 2d vertex (Z = 0.0f) with color.
     */
    public void v2dc(float x, float y, Color c) {
        this.c(c);
        this.v(x, y, 0.0f);
    }

    /**
     * Add a vertex with a specfic UV.
     */
    public void v2duv(float x, float y, int u, int v) {
        this.vuv(x, y, 0.0f, u, v);
    }

    /**
     * Bind a certain texture.
     */
    public void bind(Texture texture) {
        if (boundTexture != texture) end();

        if (texture == null) {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            boundTexture = null;
            return;
        }

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        boundTexture = texture;
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture.id());
    }

    /**
     * Load a texture.
     */
    public Texture loadTex(String path) {
        return texs.load(path);
    }

    /**
     * Bind a texture based off a path.
     */
    public void bind(String path) {
        if (this.texs == null) {
            throw new RuntimeException("No textures!");
        }
        bind(texs.load(path));
    }

    /**
     * Use a Textures instance.
     */
    public void useTextures(Textures texs) {
        this.texs = texs;
    }

    public void quadxyzuv(float x0, float y0, float z0, int u0, int v0,
                          float x1, float y1, float z1, int u1, int v1,
                          float x2, float y2, float z2, int u2, int v2,
                          float x3, float y3, float z3, int u3, int v3) {
        vuv(x0, y0, z0, u0, v0);
        vuv(x1, y1, z1, u1, v1);
        vuv(x2, y2, z2, u2, v2);
        vuv(x0, y0, z0, u0, v0);
        vuv(x2, y2, z2, u2, v2);
        vuv(x3, y3, z3, u3, v3);
    }

    public void quadxyz(float x0, float y0, float z0,
                        float x1, float y1, float z1,
                        float x2, float y2, float z2,
                        float x3, float y3, float z3) {
        v(x0, y0, z0);
        v(x1, y1, z1);
        v(x2, y2, z2);
        v(x0, y0, z0);
        v(x2, y2, z2);
        v(x3, y3, z3);
    }

    public void quadxy(float x0, float y0,
                       float x1, float y1,
                       float x2, float y2,
                       float x3, float y3) {
        v2d(x0, y0);
        v2d(x1, y1);
        v2d(x2, y2);
        v2d(x0, y0);
        v2d(x2, y2);
        v2d(x3, y3);
    }

    public void quadxyc(float x0, float y0, Color c0,
                       float x1, float y1, Color c1,
                       float x2, float y2, Color c2,
                       float x3, float y3, Color c3) {
        v2dc(x0, y0, c0);
        v2dc(x1, y1, c1);
        v2dc(x2, y2, c2);

        v2dc(x0, y0, c0);
        v2dc(x2, y2, c2);
        v2dc(x3, y3, c3);
    }

    public void quadxyuv(float x0, float y0, int u0, int v0,
                         float x1, float y1, int u1, int v1,
                         float x2, float y2, int u2, int v2,
                         float x3, float y3, int u3, int v3) {
        v2duv(x0, y0, u0, v0);
        v2duv(x1, y1, u1, v1);
        v2duv(x2, y2, u2, v2);
        v2duv(x0, y0, u0, v0);
        v2duv(x2, y2, u2, v2);
        v2duv(x3, y3, u3, v3);
    }

    public Texture getBoundTexture() {
        return boundTexture;
    }
}
