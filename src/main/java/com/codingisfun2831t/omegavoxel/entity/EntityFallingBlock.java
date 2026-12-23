package com.codingisfun2831t.omegavoxel.entity;

import com.codingisfun2831t.omegavoxel.Camera;
import com.codingisfun2831t.omegavoxel.NBTParseException;
import com.codingisfun2831t.omegavoxel.assets.data.RegistryKey;
import com.codingisfun2831t.omegavoxel.level.Level;
import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.level.block.BlockDef;
import com.codingisfun2831t.omegavoxel.rendering.FogInfo;
import com.codingisfun2831t.omegavoxel.rendering.ShaderProgram;
import com.codingisfun2831t.omegavoxel.rendering.VBO;
import net.querz.nbt.tag.CompoundTag;
import net.querz.nbt.tag.StringTag;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL33;

public class EntityFallingBlock extends Entity {
    private Block block;
    private VBO vbo;

    private static ShaderProgram shaders;

    public EntityFallingBlock(Level level, Block block) {
        super(level);
        this.block = block;
        this.vbo = new VBO(36);

        if (this.block != null) build();
        yd = -0.06F;
    }

    public EntityFallingBlock(Level level) {
        this(level, null);
    }

    private void build() {
        vbo.start(GL33.GL_TRIANGLES);
        block.render(null, vbo, 0, 0, 0);
        vbo.end();
    }

    @Override
    public void render(Camera c, FogInfo fog, float t, boolean interpolated) {
        if (block == null) return;
        if (shaders == null) shaders = new ShaderProgram("world");

        Matrix4f model = new Matrix4f()
                .translate(this.x - 0.5F, this.y, this.z - 0.5F);

        // projection * view * model
        Matrix4f projView = new Matrix4f(c.projection)
                .mul(c.view);

        shaders.bind();
        shaders.setUniform("uProjView", projView);
        shaders.setUniform("uModel", model);
        shaders.setUniform("uTexture", 0);
        shaders.setUniform("uCameraPos", c.position);
        shaders.setUniform("uFogStart", fog.fogStart());
        shaders.setUniform("uFogEnd", fog.fogEnd());
        shaders.setUniform("uFogColor", new Vector3f(fog.fogRed(), fog.fogGreen(), fog.fogBlue()));
        Block.bindAtlas(vbo);

        vbo.draw();

        shaders.unbind();
    }

    @Override
    public CompoundTag getNBT() {
        return super.getNBT();
    }

    @Override
    public void loadFromNBT(CompoundTag load) throws NBTParseException {
        super.loadFromNBT(load);
        Block block;
        if (load.containsKey("Block") && load.get("Block") instanceof StringTag st) {
            RegistryKey<BlockDef> blockReg = RegistryKey.of(st.getValue());
            block = Block.getBlock(blockReg);
        } else {
            block = null;
        }

        if (block == null) block = Block.SAND;

        this.block = block;
        yd = -0.06F;
        build();
    }

    @Override
    public void tickMotion() {
        super.tickMotion();

        y += yd;

        int y = (int)this.y;
        int x = (int)this.x;
        int z = (int)this.z;
        if (getLevel().getBlock(x, y, z) != null) {
            getLevel().setBlock(x, y+1, z, block);
            deleted = true;
        }
    }
}
