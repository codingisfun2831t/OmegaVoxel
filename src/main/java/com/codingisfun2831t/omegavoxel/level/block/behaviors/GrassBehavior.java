package com.codingisfun2831t.omegavoxel.level.block.behaviors;

import com.codingisfun2831t.omegavoxel.level.Level;
import com.codingisfun2831t.omegavoxel.level.RenderPass;
import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.level.block.BlockContext;
import com.codingisfun2831t.omegavoxel.ui.Color;

import java.util.Random;

public record GrassBehavior() implements RandomTickBehavior {
    @Override
    public boolean tick(BlockContext ctx) {
        Level level = ctx.level();
        Random random = ctx.random();
        int x = ctx.x();
        int y = ctx.y();
        int z = ctx.z();

        Block above = level.getBlock(x, y+1, z);
        if (blockBlocksGrass(above)) {
            level.setBlock(x, y, z, Block.DIRT);
            return false;
        }

        int sx = random.nextInt(x - 1, x + 1);
        int sy = random.nextInt(y - 3, y + 1);
        int sz = random.nextInt(z - 1, z + 1);

        Block spread = level.getBlock(sx, sy, sz);
        Block spreadAbove = level.getBlock(sx, sy + 1, sz);
        if (spread != null && spread == Block.DIRT && !blockBlocksGrass(spreadAbove)) {
            level.setBlock(sx, sy, sz, ctx.block());
        }

        return true;
    }

    private boolean blockBlocksGrass(Block b) {
        return b != null && b.getRenderPass() != RenderPass.TRANSPARENT;
    }
}
