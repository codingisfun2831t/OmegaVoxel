package com.codingisfun2831t.omegavoxel;

import com.codingisfun2831t.omegavoxel.level.Level;
import org.joml.Vector3f;

/**
 * Helper class for DDA voxel raycasting.
 */
public class Raycast {
    private Raycast() {}

    /**
     * Commit a Voxel raycast using a origin and direction, a max distance to travel, a level to
     * check blocks, and a HitResult class to output to.
     * @param origin Point in space ot start from.
     * @param direction Direction vector.
     * @param maxDistance Max distance to recognize a hit.
     * @param level Level to check if a block is solid.
     * @param out If we hit a block, a class to output the hit to.
     * @return
     */
    public static Vector3f raycast(Vector3f origin, Vector3f direction, float maxDistance, Level level, HitResult out) {
        if (out != null) out.type = HitResult.HitType.NONE;

        int mapX = (int) Math.floor(origin.x);
        int mapY = (int) Math.floor(origin.y);
        int mapZ = (int) Math.floor(origin.z);

        float deltaDistX = direction.x == 0 ? Float.POSITIVE_INFINITY : Math.abs(1.0f / direction.x);
        float deltaDistY = direction.y == 0 ? Float.POSITIVE_INFINITY : Math.abs(1.0f / direction.y);
        float deltaDistZ = direction.z == 0 ? Float.POSITIVE_INFINITY : Math.abs(1.0f / direction.z);

        int stepX, stepY, stepZ;
        float sideDistX, sideDistY, sideDistZ;

        if (direction.x < 0) {
            stepX = -1;
            sideDistX = (origin.x - mapX) * deltaDistX;
        } else {
            stepX = 1;
            sideDistX = (mapX + 1.0f - origin.x) * deltaDistX;
        }

        if (direction.y < 0) {
            stepY = -1;
            sideDistY = (origin.y - mapY) * deltaDistY;
        } else {
            stepY = 1;
            sideDistY = (mapY + 1.0f - origin.y) * deltaDistY;
        }

        if (direction.z < 0) {
            stepZ = -1;
            sideDistZ = (origin.z - mapZ) * deltaDistZ;
        } else {
            stepZ = 1;
            sideDistZ = (mapZ + 1.0f - origin.z) * deltaDistZ;
        }

        int lastSide = 0;
        float distanceTraveled = 0;

        while (distanceTraveled < maxDistance) {
            if (sideDistX < sideDistY && sideDistX < sideDistZ) {
                distanceTraveled = sideDistX;
                sideDistX += deltaDistX;
                mapX += stepX;
                lastSide = 0;
            } else if (sideDistY < sideDistZ) {
                distanceTraveled = sideDistY;
                sideDistY += deltaDistY;
                mapY += stepY;
                lastSide = 1;
            } else {
                distanceTraveled = sideDistZ;
                sideDistZ += deltaDistZ;
                mapZ += stepZ;
                lastSide = 2;
            }

            if (distanceTraveled > maxDistance) break;

            if (level.getBlock(mapX, mapY, mapZ) != null) {
                if (out != null) {
                    out.type = HitResult.HitType.BLOCK;
                    out.blockPos.set(mapX, mapY, mapZ);

                    if (lastSide == 0) {
                        out.hitFace = stepX > 0 ? Face.LEFT : Face.RIGHT;
                    } else if (lastSide == 1) {
                        out.hitFace = stepY > 0 ? Face.BOTTOM : Face.TOP;
                    } else {
                        out.hitFace = stepZ > 0 ? Face.BACK : Face.FRONT;
                    }
                }

                out.hitDistance = distanceTraveled;
                float hitX = origin.x + direction.x * distanceTraveled;
                float hitY = origin.y + direction.y * distanceTraveled;
                float hitZ = origin.z + direction.z * distanceTraveled;

                return new Vector3f(hitX, hitY, hitZ);
            }
        }

        float finalX = origin.x + direction.x * maxDistance;
        float finalY = origin.y + direction.y * maxDistance;
        float finalZ = origin.z + direction.z * maxDistance;

        if (out != null) out.type = HitResult.HitType.NONE;

        return new Vector3f(finalX, finalY, finalZ);
    }

    public static float rayIntersectAABB(
            float ox, float oy, float oz,
            float dx, float dy, float dz,
            AABB box,
            float maxDist
    ) {
        float tEnter = 0.0f;
        float tExit = maxDist;

        // X slab
        if (Math.abs(dx) < 1e-8f) {
            if (ox < box.x0 || ox > box.x1) return -1.0f;
        } else {
            float inv = 1.0f / dx;
            float t1 = (box.x0 - ox) * inv;
            float t2 = (box.x1 - ox) * inv;
            if (t1 > t2) { float tmp = t1; t1 = t2; t2 = tmp; }
            tEnter = Math.max(tEnter, t1);
            tExit = Math.min(tExit, t2);
            if (tEnter > tExit) return -1.0f;
        }

        // Y slab
        if (Math.abs(dy) < 1e-8f) {
            if (oy < box.y0 || oy > box.y1) return -1.0f;
        } else {
            float inv = 1.0f / dy;
            float t1 = (box.y0 - oy) * inv;
            float t2 = (box.y1 - oy) * inv;
            if (t1 > t2) { float tmp = t1; t1 = t2; t2 = tmp; }
            tEnter = Math.max(tEnter, t1);
            tExit = Math.min(tExit, t2);
            if (tEnter > tExit) return -1.0f;
        }

        // Z slab
        if (Math.abs(dz) < 1e-8f) {
            if (oz < box.z0 || oz > box.z1) return -1.0f;
        } else {
            float inv = 1.0f / dz;
            float t1 = (box.z0 - oz) * inv;
            float t2 = (box.z1 - oz) * inv;
            if (t1 > t2) { float tmp = t1; t1 = t2; t2 = tmp; }
            tEnter = Math.max(tEnter, t1);
            tExit = Math.min(tExit, t2);
            if (tEnter > tExit) return -1.0f;
        }

        return tEnter;
    }
}