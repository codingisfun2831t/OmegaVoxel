package com.codingisfun2831t.omegavoxel.rendering;

import com.codingisfun2831t.omegavoxel.Camera;
import com.codingisfun2831t.omegavoxel.HitResult;
import com.codingisfun2831t.omegavoxel.assets.Texture;
import com.codingisfun2831t.omegavoxel.entity.Entity;
import com.codingisfun2831t.omegavoxel.entity.EntityPlayer;
import com.codingisfun2831t.omegavoxel.level.Level;
import com.codingisfun2831t.omegavoxel.level.LevelListener;
import com.codingisfun2831t.omegavoxel.level.RenderPass;
import com.codingisfun2831t.omegavoxel.options.Options;
import com.codingisfun2831t.omegavoxel.ui.Color;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LevelRenderer implements LevelListener {
    private Level lvl;
    private IMRenderer r;
    private Options opts;

    private int xChunks;
    private int yChunks;
    private int zChunks;
    private RenderChunk[] chunks;

    public int statChunksRendered = 0;
    public int statChunksBuilt = 0;

    private final List<RenderChunk> renderChunks = new ArrayList<>();

    private int getChunkIndex(int x, int y, int z) {
        return (y * zChunks + z) * xChunks + x;
    }

    public LevelRenderer(IMRenderer r, Options opts) {
        this.r = r;
        this.opts = opts;
    }

    public void setLevel(Level lvl) {
        if (this.lvl != null) {
            this.lvl.removeListener(this);

            for (RenderChunk chunk : chunks) {
                chunk.destroy();
            }

            chunks = null;
        }

        this.lvl = lvl;
        if (lvl != null) {
            this.xChunks = (lvl.getWidth() + Level.CHUNK_SIZE - 1) / Level.CHUNK_SIZE;
            this.yChunks = (lvl.getHeight() + Level.CHUNK_SIZE - 1) / Level.CHUNK_SIZE;
            this.zChunks = (lvl.getDepth() + Level.CHUNK_SIZE - 1) / Level.CHUNK_SIZE;
            this.chunks = new RenderChunk[xChunks * yChunks * zChunks];

            for (int x = 0; x < xChunks; x++) {
                for (int y = 0; y < yChunks; y++) {
                    for (int z = 0; z < zChunks; z++) {
                        this.chunks[getChunkIndex(x, y, z)] = new RenderChunk(
                                lvl,
                                x * Level.CHUNK_SIZE,
                                y * Level.CHUNK_SIZE,
                                z * Level.CHUNK_SIZE,
                                lvl.getChunk(x, y, z)
                        );
                    }
                }
            }

            lvl.addListener(this);
        }
    }

    private static final Matrix4f projView = new Matrix4f();
    public void render(Camera c, float t, boolean unpaused, boolean renderPlayer, boolean debug) {
        if (lvl == null) return;

        renderChunks.clear();

        int render = (opts.getRenderDist()) * Level.CHUNK_SIZE;

        for (RenderChunk chunk : chunks) {
            float dx = Math.abs(chunk.chunkX() + Level.CHUNK_SIZE * 0.5f - c.position.x);
            float dz = Math.abs(chunk.chunkZ() + Level.CHUNK_SIZE * 0.5f - c.position.z);

            if (dx <= render && dz <= render && chunk.isVisible(c))
                renderChunks.add(chunk);
        }



        renderChunks.sort(Comparator.comparingDouble(chunk -> {
            float x = chunk.chunkX();
            float y = chunk.chunkY();
            float z = chunk.chunkZ();

            Vector3f direction = c.getDirection();

            return (x - c.position.x) * direction.x
                    + (y - c.position.y) * direction.y
                    + (z - c.position.z) * direction.z;
        }));
        statChunksRendered = 0;


        projView.set(c.projection).mul(c.view);
        RenderChunk.setup(projView, r, c, render - 32, render - 16,0.47f, 0.63f, 0.80f);
        for (RenderChunk chunk : renderChunks) {
            statChunksRendered++;
            chunk.render(RenderPass.NORMAL);
        }

        GL11.glDepthMask(false);
        for (RenderChunk chunk : renderChunks) {
            chunk.render(RenderPass.TRANSPARENT);
        }
        GL11.glDepthMask(true);
        RenderChunk.finish();

        // collect stats
        statChunksBuilt = 0;
        for (RenderChunk chunk : chunks) {
            if (chunk.isBuilt()) statChunksBuilt++;
        }

        for (Entity ent : lvl.getEntityList()) {
            if (ent instanceof EntityPlayer && !renderPlayer) continue;
            ent.render(c, t, unpaused);

            if (debug) drawHitbox(c, ent, t, unpaused);
        }
    }

    public void drawSelectionBox(Camera c, HitResult h) {
        if (!h.hit) return;

        BoxVBOs.render(BoxVBOs.UNIT_BOX, h.blockPos.x, h.blockPos.y, h.blockPos.z, c, Color.fromRGBA(0, 0, 0, 160));
    }

    public void drawHitbox(Camera c, Entity ent, float t, boolean unpaused) {
        float e = 0.002f;

        float x, y, z;

        if (unpaused) {
            Vector3f pos = ent.getInterpolatedPosition(t);
            x = pos.x;
            y = pos.y;
            z = pos.z;
        } else {
            x = ent.x;
            y = ent.y;
            z = ent.z;
        }

        float x0 = x - (ent.w / 2) - e;
        float y0 = y - e;
        float z0 = z - (ent.w / 2) - e;
        float x1 = x + (ent.w / 2) + e;
        float y1 = y - e + ent.h;
        float z1 = z + (ent.w / 2) + e;

        BoxVBOs.render(ent.renderHitbox, x0, y0, z0, c, Color.WHITE);

        r.start(GL11.GL_LINES);
        r.c(255, 0, 0);

        float eye = y0 + ent.eyeHeight;
        r.v(x0, eye, z0);
        r.v(x1, eye, z0);

        r.v(x1, eye, z0);
        r.v(x1, eye, z1);

        r.v(x1, eye, z1);
        r.v(x0, eye, z1);

        r.v(x0, eye, z1);
        r.v(x0, eye, z0);

        r.end();

        GL11.glDepthMask(true);
    }

    private void setDirty(int x0, int y0, int z0, int x1, int y1, int z1)
    {
        x0 /= 16;
        x1 /= 16;
        y0 /= 16;
        y1 /= 16;
        z0 /= 16;
        z1 /= 16;
        if (x0 < 0)
        {
            x0 = 0;
        }

        if (y0 < 0)
        {
            y0 = 0;
        }

        if (z0 < 0)
        {
            z0 = 0;
        }

        if (x1 >= xChunks)
        {
            x1 = xChunks - 1;
        }

        if (y1 >= yChunks)
        {
            y1 = yChunks - 1;
        }

        if (z1 >= zChunks)
        {
            z1 = zChunks - 1;
        }

        for (int x = x0; x <= x1; x++)
        {
            for (int y = y0; y <= y1; y++)
            {
                for (int z = z0; z <= z1; z++)
                {
                    chunks[getChunkIndex(x, y, z)].markDirty();
                }
            }
        }
    }


    @Override
    public void blockChanged(int x, int y, int z) {
        setDirty(x - 1, y - 1, z - 1, x + 1, y + 1, z + 1);

    }

    @Override
    public void lightColumnChanged(int x, int z, int y0, int y1)
    {
        setDirty(x - 1, y0 - 1, z - 1, x + 1, y1 + 1, z + 1);
    }

    public int getChunkCount() {
        return chunks.length;
    }
}