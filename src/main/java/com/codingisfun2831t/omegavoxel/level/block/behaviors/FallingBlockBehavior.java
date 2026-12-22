package com.codingisfun2831t.omegavoxel.level.block.behaviors;

import com.codingisfun2831t.omegavoxel.entity.EntityFallingBlock;
import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.level.block.BlockContext;

public class FallingBlockBehavior implements NeighborChangedBehavior {
    @Override
    public boolean neighborChanged(BlockContext ctx, int nx, int ny, int nz, Block old, Block newBlock) {
        System.out.println("fallin block outside, " + nx + " " + ny + " " + nz);
        System.out.println("need it to be" + ctx.x()  + " " + ctx.y()  + " " + ctx.z() + " to fall");
        System.out.println(newBlock == null ? "Air" : newBlock.getName());
        if (nx == ctx.x() && ny == ctx.y() - 1 && nz == ctx.z() && newBlock == null) {
            System.out.println("fallin block inside");
            // fall
            ctx.level().setBlock(ctx.x(), ctx.y(), ctx.z(), null);

            EntityFallingBlock ent = new EntityFallingBlock(ctx.level(), ctx.block());
            ent.setPos(ctx.x() + 0.5F, ctx.y(), ctx.z() + 0.5F);
            ctx.level().spawnEntity(ent);

            return false;
        }

        return true;
    }
}
