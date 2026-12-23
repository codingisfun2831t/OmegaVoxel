package com.codingisfun2831t.omegavoxel;

import com.codingisfun2831t.omegavoxel.options.Options;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

public class Camera {
    public Vector3f position;
    public float yaw;
    public float pitch;

    public Matrix4f projection;
    public Matrix4f view;

    private float[] matrixBuf;

    public Matrix4f projView = new Matrix4f();
    private FrustumIntersection frustum = new FrustumIntersection();

    private Options options;

    public Camera(Options options) {
        this.position = new Vector3f(0, 0, 0);
        this.yaw = 0;
        this.pitch = 0;
        this.projection = new Matrix4f();
        this.view = new Matrix4f();
        this.matrixBuf = new float[16];
        this.options = options;
    }

    public void setup(int width, int height) {
        if (height == 0) height = 1;

        float aspect = (float) width / (float) height;

        projection.setPerspective(
                        (float) Math.toRadians(options.getFOV()),
                        aspect,
                        0.05f,
                        1000.0f
                );

        view.identity()
                .rotateX((float) Math.toRadians(-pitch))
                .rotateY((float) Math.toRadians(yaw + 180.0f))
                .translate(-position.x, -position.y, -position.z);

        projView.set(projection).mul(view);
        frustum.set(projView);
    }

    public boolean boxInFrustum(float x0, float y0, float z0, float x1, float y1, float z1) {
        return frustum.testAab(x0, y0, z0, x1, y1, z1);
    }

    public Vector3f getDirection() {
        float yawRad = (float) Math.toRadians(yaw);
        float pitchRad = (float) Math.toRadians(pitch);

        return new Vector3f(
                -(float) Math.sin(yawRad) * (float) Math.cos(pitchRad),
                 (float) Math.sin(pitchRad),
                (float) Math.cos(yawRad) * (float) Math.cos(pitchRad)
        );
    }
}