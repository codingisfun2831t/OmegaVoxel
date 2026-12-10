package com.codingisfun2831t.omegavoxel.level.chunk;

import net.querz.nbt.tag.CompoundTag;

public class PackedIntArray {
    private final long[] data;
    public final int bitsPerValue;
    private final long mask;
    private final int valuesPerWord;
    public final int size;

    public PackedIntArray(int size, int bitsPerValue) {
        if (bitsPerValue < 1 || bitsPerValue > 32) {
            throw new IllegalArgumentException("bitsPerValue must be between 1 and 32");
        }
        this.size = size;
        this.bitsPerValue = bitsPerValue;
        this.mask = (1L << bitsPerValue) - 1;
        this.valuesPerWord = 64 / bitsPerValue;
        this.data = new long[(size + valuesPerWord - 1) / valuesPerWord];
    }

    public PackedIntArray(int size, int bitsPerValue, long[] data) throws IllegalArgumentException {
        if (bitsPerValue < 1 || bitsPerValue > 32) {
            throw new IllegalArgumentException("bitsPerValue must be between 1 and 32");
        }
        this.size = size;
        this.bitsPerValue = bitsPerValue;
        this.mask = (1L << bitsPerValue) - 1;
        this.valuesPerWord = 64 / bitsPerValue;

        int expectedLength = (size + valuesPerWord - 1) / valuesPerWord;
        if (data.length != expectedLength) {
            throw new IllegalArgumentException("Expected PackedIntArray size of " + expectedLength + ", got " + data.length + " longs!");
        }

        this.data = data.clone();
    }

    public void set(int index, int value) {
        int wordIndex = index / valuesPerWord;
        int bitOffset = (index % valuesPerWord) * bitsPerValue;

        // Clear existing bits, then write new value
        data[wordIndex] = (data[wordIndex] & ~(mask << bitOffset))
                | ((value & mask) << bitOffset);
    }

    public int get(int index) {
        int wordIndex = index / valuesPerWord;
        int bitOffset = (index % valuesPerWord) * bitsPerValue;

        return (int) ((data[wordIndex] >>> bitOffset) & mask);
    }

    public PackedIntArray expand() {
        if (bitsPerValue >= 32) {
            throw new IllegalStateException("Cannot expand beyond 32 bits per value");
        }

        PackedIntArray expanded = new PackedIntArray(size, bitsPerValue + 1);
        for (int i = 0; i < size; i++) {
            expanded.set(i, get(i));
        }
        return expanded;
    }

    public static int minBits(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Input must be non-negative");
        }

        if (n == 0) {
            return 1;
        }
        return 32 - Integer.numberOfLeadingZeros(n);
    }

    public PackedIntArray compress() {
        int maxVal = 0;
        for (int i = 0; i < size; i++) {
            int val = get(i);
            if (val > maxVal) maxVal = val;
        }

        int newBitsPerValue = minBits(maxVal);
        if (newBitsPerValue == bitsPerValue) return this;

        PackedIntArray compressed = new PackedIntArray(size, newBitsPerValue);
        for (int i = 0; i < size; i++) {
            compressed.set(i, get(i));
        }
        return compressed;
    }

    public boolean contains(int val) {
        for (int i = 0; i < size; i++) {
            if (get(i) == val) return true;
        }

        return false;
    }

    public void putInTag(CompoundTag tag, String str) {
        tag.putLongArray(str, data);
    }
}
