package com.codingisfun2831t.omegavoxel;

import com.codingisfun2831t.omegavoxel.entity.Entity;
import org.joml.Vector3i;

public class HitResult {
    public Vector3i blockPos = new Vector3i();
    public Face hitFace = Face.NONE;
    public Entity hitEntity = null;
    public float hitDistance = 0;
    public HitType type = HitType.NONE;

    public enum HitType {
        NONE,
        BLOCK,
        ENTITY
    }

    public String toString() {
        if (type == HitType.NONE) {
            return "no hit";
        } else if (type == HitType.BLOCK) {
            return "block hit from " + hitDistance + " blocks away on face " + hitFace.toString() +
                    " at x: " + blockPos.x +
                    " y: " + blockPos.y +
                    " z: " + blockPos.z;
        } else {
            return "entity hit from " + hitDistance + " blocks away," +
                    " at x: " + hitEntity.x +
                    " y: " + hitEntity.y +
                    " z: " + hitEntity.z + "(" + hitEntity.getId() + ")";
        }
    }
}
