package com.codingisfun2831t.omegavoxel.rendering;

import com.codingisfun2831t.omegavoxel.assets.Texture;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

public class VBO extends BaseRenderer {
    private int vaoId;
    private int vboId;

    private boolean dynamic;

    private int capacity; // size of buffer
    private int vertexIndex;
    private ByteBuffer buf; // buffer

    //
    // 4-byte floats:
    // X, Y, Z - float
    // Color - int (0xAABBGGRR)
    // U, V - float
    private static final int STRIDE_BYTES = 24;

    public VBO(int initalCapacity, boolean dynamic) {

        this.capacity = initalCapacity;
        this.dynamic = dynamic;

        buf = MemoryUtil.memAlloc(capacity * STRIDE_BYTES);
        vaoId = GL33.glGenVertexArrays();
        vboId = GL33.glGenBuffers();

        GL33.glBindVertexArray(vaoId);
        GL33.glBindBuffer(GL33.GL_ARRAY_BUFFER, vboId);

        // pos
        GL33.glVertexAttribPointer(
                0, 3, GL33.GL_FLOAT, false, STRIDE_BYTES, 0L
        );
        GL33.glEnableVertexAttribArray(0);

        // color
        GL33.glVertexAttribPointer(
                1, 4, GL33.GL_UNSIGNED_BYTE, true, STRIDE_BYTES,
                (long) (Float.BYTES * 3)
        );
        GL33.glEnableVertexAttribArray(1);

        // UV
        GL33.glVertexAttribPointer(
                2, 2, GL33.GL_FLOAT, false, STRIDE_BYTES,
                (long) (Float.BYTES * 3 + 4)
        );
        GL33.glEnableVertexAttribArray(2);

        GL33.glBindBuffer(GL33.GL_ARRAY_BUFFER, 0);
        GL33.glBindVertexArray(0);
    }

    public VBO(int initalCapacity) {
        this(initalCapacity, true);
    }

    private void doubleCapacity() {
        int position = buf.position();
        int newCapacity = capacity * 2;

        buf = MemoryUtil.memRealloc(buf, newCapacity * STRIDE_BYTES);

        buf.position(position);
        buf.limit(buf.capacity());

        capacity = newCapacity;
    }

    @Override
    public void start(int prim) {
        vertexIndex = 0;

        buf.clear();
        buf.limit(buf.capacity());

        this.primitive = prim;
    }

    @Override
    public void end() {
        buf.flip();

        GL33.glBindBuffer(GL33.GL_ARRAY_BUFFER, vboId);
        GL33.glBufferData(
                GL33.GL_ARRAY_BUFFER,
                buf,
                dynamic ? GL33.GL_DYNAMIC_DRAW : GL33.GL_STATIC_DRAW
        );
        GL33.glBindBuffer(GL33.GL_ARRAY_BUFFER, 0);

        buf.clear();
    }

    @Override
    public void c(int r, int g, int b, int a) {
        this.colorPacked = ((a & 0xFF) << 24) | ((b & 0xFF) << 16) | ((g & 0xFF) << 8) | (r & 0xFF);
    }

    @Override
    public void uv(float u, float v) {
        this.u = u;
        this.v = v;
    }

    @Override
    public void v(float x, float y, float z) {
        // too many?
        if (buf.remaining() < STRIDE_BYTES) {
            doubleCapacity();
        }

        // put vertex data
        buf.putFloat(x);
        buf.putFloat(y);
        buf.putFloat(z);
        buf.putInt(colorPacked);
        buf.putFloat(this.u);
        buf.putFloat(this.v);

        vertexIndex++;
    }

    public void draw() {
        if (vertexIndex == 0) return;

        GL33.glBindVertexArray(vaoId);

        GL33.glDrawArrays(primitive, 0, vertexIndex);

        GL33.glBindVertexArray(0);
    }

    public void destroy() {
        GL33.glDeleteVertexArrays(vaoId);
        GL33.glDeleteBuffers(vboId);

        if (buf != null) {
            MemoryUtil.memFree(buf);
            buf = null;
        }
    }
}
