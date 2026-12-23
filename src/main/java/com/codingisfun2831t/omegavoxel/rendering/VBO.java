package com.codingisfun2831t.omegavoxel.rendering;

import com.codingisfun2831t.omegavoxel.assets.Texture;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

import static org.lwjgl.opengl.GL33.*;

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
        vaoId = glGenVertexArrays();
        vboId = glGenBuffers();

        glBindVertexArray(vaoId);
        glBindBuffer(GL_ARRAY_BUFFER, vboId);

        // pos
        glVertexAttribPointer(
                0, 3, GL_FLOAT, false, STRIDE_BYTES, 0L
        );
        glEnableVertexAttribArray(0);

        // color
        glVertexAttribPointer(
                1, 4, GL_UNSIGNED_BYTE, true, STRIDE_BYTES,
                (long) (Float.BYTES * 3)
        );
        glEnableVertexAttribArray(1);

        // UV
        glVertexAttribPointer(
                2, 2, GL_FLOAT, false, STRIDE_BYTES,
                (long) (Float.BYTES * 3 + 4)
        );
        glEnableVertexAttribArray(2);

        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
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

        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBufferData(
                GL_ARRAY_BUFFER,
                buf,
                dynamic ? GL_DYNAMIC_DRAW : GL_STATIC_DRAW
        );
        glBindBuffer(GL_ARRAY_BUFFER, 0);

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

        glBindVertexArray(vaoId);

        glDrawArrays(primitive, 0, vertexIndex);

        glBindVertexArray(0);
    }

    public void destroy() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(vboId);

        if (buf != null) {
            MemoryUtil.memFree(buf);
            buf = null;
        }
    }
}
