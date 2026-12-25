package com.codingisfun2831t.omegavoxel.rendering;

import com.codingisfun2831t.omegavoxel.Camera;
import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.level.Level;
import com.codingisfun2831t.omegavoxel.level.RenderPass;
import com.codingisfun2831t.omegavoxel.level.chunk.Chunk;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static org.lwjgl.opengl.GL33.*;

public class RenderChunk {
    private int x0;
    private int y0;
    private int z0;
    private int x1;
    private int y1;
    private int z1;

    private Level lvl;

    private VBO vbo1;
    private VBO vbo2;
    private boolean dirty = true;

    public static final int MAX_UPDATES = 50;
    public static int updatesThisFrame = 0;
    public static int totalUpdates = 0;

    private int vertexCount = 0;

    private static ShaderProgram shaders;

    public RenderChunk(Level lvl, int x, int y, int z, Chunk chunk) {
        this.x0 = x;
        this.y0 = y;
        this.z0 = z;
        this.x1 = x + chunk.width;
        this.y1 = y + chunk.height;
        this.z1 = z + chunk.depth;
        this.lvl = lvl;
        this.vbo1 = new VBO(2048);
        this.vbo2 = new VBO(2048);
    }

    public void markDirty() {
        dirty = true;
    }

    private void rebuildPass(int idx, RenderPass pass) {
        VBO vbo = pass == RenderPass.NORMAL ? vbo1 : vbo2;
        Block.bindAtlas(vbo);
        vbo.start(GL_TRIANGLES);

        for (int x = x0; x < x1; x++) {
            for (int y = y0; y < y1; y++) {
                for (int z = z0; z < z1; z++) {
                    Block b = lvl.getBlock(x, y, z);

                    if (b != null && b.getRenderPass() == pass) {
                        b.render(lvl, vbo, x, y, z);
                    }
                }
            }
        }
        vbo.end();
    }

    private boolean built;
    public void rebuild() {
        vertexCount = 0;
        rebuildPass(0, RenderPass.NORMAL);
        rebuildPass(1, RenderPass.TRANSPARENT);

        dirty = false;
        built = true;
    }

    public void destroy() {
        vbo1.destroy();
        vbo2.destroy();
    }

    public void render(RenderPass pass) {
        if (dirty && updatesThisFrame < MAX_UPDATES) {
            rebuild();
            updatesThisFrame++;
            totalUpdates++;
        }

        if (!built) return;

        if (pass == RenderPass.NORMAL) {
            Block.bindAtlas(vbo1);
            vbo1.draw();
        } else if (pass == RenderPass.TRANSPARENT) {
            Block.bindAtlas(vbo2);
            vbo2.draw();
        }
    }

    public boolean isBuilt() {
        return built;
    }

    public int chunkX() {
        return x0 + ((x1 - x0) / 2);
    }

    public int chunkY() {
        return y0 + ((y1 - y0) / 2);
    }

    public int chunkZ() {
        return z0 + ((z1 - z0) / 2);
    }

    public boolean isVisible(Camera c) {
        return c.boxInFrustum(x0, y0, z0, x1, y1, z1);
    }

    public int getVertexCount() {
        return vertexCount;
    }


    public static void setup(Matrix4f projView, Camera c, FogInfo fog) {
        if (shaders == null) shaders = new ShaderProgram("world");

        glActiveTexture(GL_TEXTURE0);
        shaders.bind();


        shaders.setUniform("uProjView", projView);
        shaders.setUniform("uModel", new Matrix4f());
        shaders.setUniform("uTexture", 0);
        shaders.setUniform("uCameraPos", c.position);
        shaders.setUniform("uFogStart", fog.fogStart());
        shaders.setUniform("uFogEnd", fog.fogEnd());
        shaders.setUniform("uFogColor", new Vector3f(fog.fogRed(), fog.fogGreen(), fog.fogBlue()));
        shaders.setUniform("colorMultiplier", new Vector3f(1.0F, 1.0F, 1.0F));
    }
    public static void finish() { shaders.unbind(); }
}
