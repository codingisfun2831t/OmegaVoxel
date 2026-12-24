package com.codingisfun2831t.omegavoxel.rendering;

import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

public class GrowableElementBuffer<T> {
    private int capacity; // size of buffer
    private final Writer<T> writer;
    public final int elementSize;
    private int index;

    private ByteBuffer buf; // buffer
    
    public GrowableElementBuffer(int initalCapacity, int elementSize, Writer<T> writer) {
        this.capacity = initalCapacity;
        this.elementSize = elementSize;
        this.writer = writer;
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

    @FunctionalInterface
    public interface Writer<T> {
        void write(T value, ByteBuffer target);
    }

    public void add(T item) {
        // too many?
        if (buf.remaining() < elementSize) {
            doubleCapacity();
        }

        writer.write(item, buf);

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
