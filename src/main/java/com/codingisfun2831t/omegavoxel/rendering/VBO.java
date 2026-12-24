package com.codingisfun2831t.omegavoxel.rendering;

import com.codingisfun2831t.omegavoxel.assets.Texture;
import com.codingisfun2831t.omegavoxel.assets.Textures;
import com.codingisfun2831t.omegavoxel.ui.Color;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

import static org.lwjgl.opengl.GL33.*;

public class VBO {
    private Vertex vertex;
    protected int primitive; // GL primitive

    // texture
    protected Texture boundTexture = null; // currently bound texture
    protected Textures texs; // textures for path lookup

    // GL stuff
    private int vaoId;
    private int vboId;
    private int eboId;
    private boolean dynamic;

    private GrowableElementBuffer<Vertex> vertices;
    private GrowableIntBuffer indices;
    private int vertexCount = 0;
    private int indexCount = 0;

    //
    // 4-byte floats:
    // X, Y, Z - float
    // Color - int (0xAABBGGRR)
    // U, V - float
    private static final int VERTEX_SIZE = 24;

    public VBO(int initalCapacity, boolean dynamic) {
        this.dynamic = dynamic;

        this.vertex = new Vertex();
        this.vertices = new GrowableElementBuffer<>(initalCapacity, VERTEX_SIZE, (Vertex v, ByteBuffer buf) -> {
            buf.putFloat(v.x);
            buf.putFloat(v.y);
            buf.putFloat(v.z);
            buf.putInt(v.color);
            buf.putFloat(v.u);
            buf.putFloat(v.v);
        });
        this.indices = new GrowableIntBuffer(initalCapacity);

        vaoId = glGenVertexArrays();
        vboId = glGenBuffers();
        eboId = glGenBuffers();

        glBindVertexArray(vaoId);
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboId);

        // pos
        glVertexAttribPointer(
                0, 3, GL_FLOAT, false, VERTEX_SIZE, 0L
        );
        glEnableVertexAttribArray(0);

        // color
        glVertexAttribPointer(
                1, 4, GL_UNSIGNED_BYTE, true, VERTEX_SIZE,
                (long) (Float.BYTES * 3)
        );
        glEnableVertexAttribArray(1);

        // UV
        glVertexAttribPointer(
                2, 2, GL_FLOAT, false, VERTEX_SIZE,
                (long) (Float.BYTES * 3 + 4)
        );
        glEnableVertexAttribArray(2);

        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
    }

    public VBO(int initalCapacity) {
        this(initalCapacity, true);
    }

    public void start(int prim) {
        vertices.clear();
        vertexCount = 0;

        indices.clear();
        indexCount = 0;

        this.primitive = prim;
    }

    public void end() {
        int usage = dynamic ? GL_DYNAMIC_DRAW : GL_STATIC_DRAW;

        ByteBuffer vBuf = vertices.getBuf();
        vBuf.flip();
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBufferData(GL_ARRAY_BUFFER, vBuf, usage);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        vBuf.clear();

        if (indexCount > 0) {
            ByteBuffer iBuf = indices.getBuf();
            iBuf.flip();
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboId);
            glBufferData(GL_ELEMENT_ARRAY_BUFFER, iBuf, usage);
            iBuf.clear();
        }
    }

    public void c(int r, int g, int b, int a) {
        vertex.color = ((a & 0xFF) << 24) | ((b & 0xFF) << 16) | ((g & 0xFF) << 8) | (r & 0xFF);
    }

    public void uv(float u, float v) {
        vertex.u = u;
        vertex.v = v;
    }

    public int v(float x, float y, float z) {
        vertex.x = x;
        vertex.y = y;
        vertex.z = z;

        vertices.add(vertex);
        return vertexCount++;
    }

    public void idx(int i) {
        indices.add(i);
        indexCount++;
    }

    public void line(int a, int b) {
        idx(a);
        idx(b);
    }

    public void tri(int a, int b, int c) {
        idx(a);
        idx(b);
        idx(c);
    }

    public void quad(int i0, int i1, int i2, int i3) {
        tri(i0, i1, i2);
        tri(i0, i2, i3);
    }


    public void draw() {
        if (vertexCount == 0) return;

        glBindVertexArray(vaoId);
        if (indexCount > 0) {
            glDrawElements(primitive, indexCount, GL_UNSIGNED_INT, 0L);
        } else {
            glDrawArrays(primitive, 0, vertexCount);
        }
        glBindVertexArray(0);
    }

    public void destroy() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(vboId);

        if (vertices != null) {
            vertices.free();
            vertices = null;
        }
    }

    /**
     * Set the vertex color (RGB, 0 to 255)
     */
    public void c(int r, int g, int b) {
        c(r, g, b, 255);
    }

    /**
     * Set the vertex color (Color class)
     */
    public void c(Color c) {
        this.c(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha());
    }

    /**
     * Set UV using int's, translated to floats using the bound texture.
     * Can't work if theres no bound texture!
     */
    public void uv(int u, int v) {
        if (boundTexture == null) {
            throw new RuntimeException("Can't base UV off texture size when there isn't one.");
        }
        uv((float) u / boundTexture.width(), (float) v / boundTexture.height());
    }

    /**
     * Add a vertex with a specfic UV.
     */
    public int vuv(float x, float y, float z, float u, float v) {
        uv(u, v);
        return v(x, y, z);
    }

    /**
     * Add a vertex with a specfic UV (ints)
     */
    public int vuv(float x, float y, float z, int u, int v) {
        uv(u, v);
        return v(x, y, z);
    }

    /**
     * Add a 2d vertex (Z = 0.0f).
     */
    public int v2d(float x, float y) {
        return this.v(x, y, 0.0f);
    }

    /**
     * Add a 2d vertex (Z = 0.0f) with color.
     */
    public int v2dc(float x, float y, Color c) {
        this.c(c);
        return this.v(x, y, 0.0f);
    }

    /**
     * Add a vertex with a specfic UV.
     */
    public int v2duv(float x, float y, int u, int v) {
        return this.vuv(x, y, 0.0f, u, v);
    }

    /**
     * Bind a certain texture.
     */
    public void bind(Texture texture) {
        if (texture == null) {
            glDisable(GL_TEXTURE_2D);
            boundTexture = null;
            return;
        }

        glEnable(GL_TEXTURE_2D);
        boundTexture = texture;
        glBindTexture(GL_TEXTURE_2D, texture.id());
    }

    /**
     * Load a texture.
     */
    public Texture loadTex(String path) {
        return texs.load(path);
    }

    /**
     * Bind a texture based off a path.
     */
    public void bind(String path) {
        if (this.texs == null) {
            throw new RuntimeException("No textures!");
        }
        bind(texs.load(path));
    }

    /**
     * Use a Textures instance.
     */
    public void useTextures(Textures texs) {
        this.texs = texs;
    }

    public void quadxyzuv(float x0, float y0, float z0, int u0, int v0,
                          float x1, float y1, float z1, int u1, int v1,
                          float x2, float y2, float z2, int u2, int v2,
                          float x3, float y3, float z3, int u3, int v3) {
        quad(
                vuv(x0, y0, z0, u0, v0),
                vuv(x1, y1, z1, u1, v1),
                vuv(x2, y2, z2, u2, v2),
                vuv(x3, y3, z3, u3, v3)
        );
    }

    public void quadxyz(float x0, float y0, float z0,
                        float x1, float y1, float z1,
                        float x2, float y2, float z2,
                        float x3, float y3, float z3) {
        quad(
                v(x0, y0, z0),
                v(x1, y1, z1),
                v(x2, y2, z2),
                v(x3, y3, z3)
        );
    }

    public void quadxy(float x0, float y0,
                       float x1, float y1,
                       float x2, float y2,
                       float x3, float y3) {
        quad(
                v2d(x0, y0),
                v2d(x1, y1),
                v2d(x2, y2),
                v2d(x3, y3)
        );
    }

    public void quadxyc(float x0, float y0, Color c0,
                        float x1, float y1, Color c1,
                        float x2, float y2, Color c2,
                        float x3, float y3, Color c3) {
        quad(
                v2dc(x0, y0, c0),
                v2dc(x1, y1, c1),
                v2dc(x2, y2, c2),
                v2dc(x3, y3, c3)
        );
    }

    public void quadxyuv(float x0, float y0, int u0, int v0,
                         float x1, float y1, int u1, int v1,
                         float x2, float y2, int u2, int v2,
                         float x3, float y3, int u3, int v3) {
        quad(
            v2duv(x0, y0, u0, v0),
            v2duv(x1, y1, u1, v1),
            v2duv(x2, y2, u2, v2),
            v2duv(x3, y3, u3, v3)
        );
    }

    public void linexyz(float x0, float y0, float z0,
                   float x1, float y1, float z1) {
        line(
            v(x0, y0, z0),
            v(x1, y1, z1)
        );
    }

    public Texture getBoundTexture() {
        return boundTexture;
    }

    private class Vertex {
        private int color;
        private float u;
        private float v;
        private float x;
        private float y;
        private float z;
    }
}
