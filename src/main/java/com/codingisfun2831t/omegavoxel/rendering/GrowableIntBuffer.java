package com.codingisfun2831t.omegavoxel.rendering;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

public class GrowableIntBuffer {
    private int capacity; // size of buffer
    private int index;

    private ByteBuffer buf; // buffer

    private static final int elementSize = Integer.BYTES;

    public GrowableIntBuffer(int initalCapacity) {
        this.capacity = initalCapacity;
        buf = MemoryUtil.memAlloc(capacity * elementSize);
    }

    public int getIndex() {
        return index;
    }

    public ByteBuffer getBuf() {
        return buf;
    }

    private void doubleCapacity() {
        int position = buf.position();
        int newCapacity = capacity * 2;

        buf = MemoryUtil.memRealloc(buf, newCapacity * elementSize);

        buf.position(position);
        buf.limit(buf.capacity());

        capacity = newCapacity;
    }

    public void add(int item) {
        // too many?
        if (buf.remaining() < elementSize) {
            doubleCapacity();
        }

        buf.putInt(item);

        index++;
    }

    public void clear() {
        index = 0;

        buf.clear();
        buf.limit(buf.capacity());
    }

    public void free() {
        MemoryUtil.memFree(buf);
    }
}

