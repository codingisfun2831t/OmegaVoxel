package com.codingisfun2831t.omegavoxel.rendering;

import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

/**
 * Main class responsible for rendering vertex data.
 */
public class IMRenderer extends BaseRenderer {
    // global instance
    private static final IMRenderer INSTANCE = new IMRenderer(250_000);

    /**
     * Get global renderer instance.
     */
    public static IMRenderer getInstance() { return INSTANCE; }

    //
    // 4-byte floats:
    // X, Y, Z - float
    // Color - int (0xAABBGGRR)
    // U, V - float
    private static final int STRIDE_BYTES = 24;

    private final int maxVertex; // max vertex count
    private ByteBuffer buf; // buffer
    private int vertexCount = 0; // current amount of vertices in buf.

    private IMRenderer(int maxVertex) {
        this.maxVertex = maxVertex;
        this.buf = MemoryUtil.memAlloc(maxVertex * STRIDE_BYTES);
    }

    /**
     * Start drawing a new type of primitives. Flushes if new type of primitive.
     */
    @Override
    public void start(int prim) {
        // flush if theres any existing vertices and this is a new prim
        if (vertexCount > 0 && primitive != prim) {
            end();
        }

        primitive = prim;
    }

    /**
     * Send the vertex data to the GPU.
     */
    @Override
    public void end() {
        // ignore if no vertexs
        if (vertexCount == 0) {
            buf.clear();
            return;
        }

        // reading
        buf.flip();

        // arrays
        GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
        GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
        GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);

        // XYZ, floats
        buf.position(0);//random.nextInt(11));
        GL11.glVertexPointer(3, GL11.GL_FLOAT, STRIDE_BYTES, buf);

        // RGBA, unsigned bytes
        buf.position(12);
        GL11.glColorPointer(4, GL11.GL_UNSIGNED_BYTE, STRIDE_BYTES, buf);

        // UV, floats
        buf.position(16);
        GL11.glTexCoordPointer(2, GL11.GL_FLOAT, STRIDE_BYTES, buf);

        // draw!
        GL11.glDrawArrays(primitive, 0, vertexCount);

        // cleanup
        GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
        GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);
        GL11.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);

        buf.clear();
        vertexCount = 0;
    }

    /**
     * Set the vertex color (RGBA, 0 to 255)
     */
    @Override
    public void c(int r, int g, int b, int a) {
        // bit math... yay...
        this.colorPacked = ((a & 0xFF) << 24) | ((b & 0xFF) << 16) | ((g & 0xFF) << 8) | (r & 0xFF);
    }

    /**
     * Set UV using floats
     */
    @Override
    public void uv(float u, float v) {
        this.u = u;
        this.v = v;
    }

    /**
     * Add a new vertex.
     */
    @Override
    public void v(float x, float y, float z) {
        // too many?
        if (vertexCount + 1 >= maxVertex) {
            end();
        }

        // put vertex data
        buf.putFloat(x);
        buf.putFloat(y);
        buf.putFloat(z);
        buf.putInt(colorPacked);
        buf.putFloat(this.u);
        buf.putFloat(this.v);

        vertexCount++;
    }

    /**
     * Free the memory used.
     */
    public void destroy() {
        if (buf != null) {
            MemoryUtil.memFree(buf);
            buf = null;
        }
    }
}
