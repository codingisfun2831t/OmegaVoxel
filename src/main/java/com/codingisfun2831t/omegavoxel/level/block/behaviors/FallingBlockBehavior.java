package com.codingisfun2831t.omegavoxel.level.block.behaviors;

import com.codingisfun2831t.omegavoxel.entity.EntityFallingBlock;
import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.level.block.BlockContext;

public class FallingBlockBehavior implements NeighborChangedBehavior, PlacedBehavior {
    @Override
    public boolean neighborChanged(BlockContext ctx, int nx, int ny, int nz, Block old, Block newBlock) {
        if (ctx.level().getBlock(ctx.x(), ctx.y() - 1, ctx.z()) == null) {
            fall(ctx);

            return false;
        }

        return true;
    }

    @Override
    public boolean onPlaced(BlockContext ctx) {
        if (ctx.level().getBlock(ctx.x(), ctx.y() - 1, ctx.z()) == null) {
            fall(ctx);

            return false;
        }

        return true;
    }

    private void fall(BlockContext ctx) {
        ctx.level().setBlock(ctx.x(), ctx.y(), ctx.z(), null);

        EntityFallingBlock ent = new EntityFallingBlock(ctx.level(), ctx.block());
        ent.setPos(ctx.x() + 0.5F, ctx.y(), ctx.z() + 0.5F);
        ctx.level().spawnEntity(ent);

    }
}
