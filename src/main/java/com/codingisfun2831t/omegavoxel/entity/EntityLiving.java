package com.codingisfun2831t.omegavoxel.entity;

import com.codingisfun2831t.omegavoxel.Camera;
import com.codingisfun2831t.omegavoxel.level.Level;
import com.codingisfun2831t.omegavoxel.model.ModelBase;
import com.codingisfun2831t.omegavoxel.rendering.FogInfo;
import org.joml.Vector3f;

public abstract class EntityLiving extends Entity {
    public float xa;
    public float ya;

    public int hp;
    public int maxhp;
    private int hitTime = 0;

    protected ModelBase model;

    public EntityLiving(Level level) {
        super(level);

        this.xa = 0;
        this.ya = 0;

        this.maxhp = 20;
        this.hp = maxhp;
    }

    @Override
    public void tickMotion() {
        super.tickMotion();

        // move
        this.moveRelative(xa, ya, this.onGround ? 0.02F : 0.005F);
        this.yd = (float)((double)this.yd - 0.005D);

        this.move(this.xd, this.yd, this.zd);

        // friction/gravity/air resistance
        this.xd *= 0.91F;
        this.yd *= 0.98F;
        this.zd *= 0.91F;
        if(this.onGround) {
            this.xd *= 0.8F;
            this.zd *= 0.8F;
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (hitTime > 0) hitTime--;
        if (hp <= 0) deleted = true;
    }

    @Override
    public void render(Camera c, FogInfo fog, float t, boolean interpolated) {
        model.yawRotation = yaw;

        model.hit = hitTime > 0;

        if (interpolated)
            model.render(c, fog, xo + (x - xo) * t, yo + (y - yo) * t, zo + (z - zo) * t);
        else
            model.render(c, fog, x, y, z);
    }

    public void hit(Camera cam) {
        if (hitTime > 0) return;

        hitTime = 30;
        hp -= 3;

        float knockback = 0.15f;

        Vector3f dir = cam.getDirection();
        float len = (float) Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        if (len > 1e-6f) {
            xd += (dir.x / len) * knockback;
            zd += (dir.z / len) * knockback;
        }
        yd = Math.max(yd, knockback * 1.25f);
    }

}
