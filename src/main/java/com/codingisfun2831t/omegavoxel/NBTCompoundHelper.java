package com.codingisfun2831t.omegavoxel;

import net.querz.nbt.tag.*;

public class NBTCompoundHelper {
    public final String type;
    public final CompoundTag tag;

    public NBTCompoundHelper(String type, CompoundTag tag) {
        this.type = type;
        this.tag = tag;
    }

    public String getTagClassName(Class<?> clazz) {
        if (clazz == null || clazz == EndTag.class) return "End";
        if (clazz == ByteTag.class) return "byte";
        if (clazz == ShortTag.class) return "short";
        if (clazz == IntTag.class) return "int";
        if (clazz == LongTag.class) return "long";
        if (clazz == FloatTag.class) return "float";
        if (clazz == DoubleTag.class) return "double";
        if (clazz == StringTag.class) return "string";
        if (clazz == CompoundTag.class) return "Compound";
        if (clazz == ListTag.class) return "List";
        if (clazz == ByteArrayTag.class) return "byte[]";
        if (clazz == IntArrayTag.class) return "int[]";
        if (clazz == LongArrayTag.class) return "long[]";
        return clazz.getSimpleName();
    }

    public String getTagName(Tag<?> tag) {
        if (tag == null) return "null";
        return switch (tag) {
            case ListTag<?> lt -> "List<" + getTagClassName(lt.getTypeClass()) + ">";
            default -> getTagClassName(tag.getClass());
        };
    }



    public int getInteger(String key) throws NBTParseException {
        if (!tag.containsKey(key)) throw new NBTParseException(this, key, "Doesn't exist in NBT");
        if (!(tag.get(key) instanceof IntTag t))
            throw new NBTParseException(this, key, String.format(
                    "Expected type int, got %s", getTagName(tag.get(key))
            ));

        return t.asInt();
    }
    public float getFloat(String key) throws NBTParseException {
        if (!tag.containsKey(key)) throw new NBTParseException(this, key, "Doesn't exist in NBT");
        if (!(tag.get(key) instanceof FloatTag t))
            throw new NBTParseException(this, key, String.format(
                    "Expected type float, got %s", getTagName(tag.get(key))
            ));

        return t.asFloat();
    }

    public String getString(String key) throws NBTParseException {
        if (!tag.containsKey(key)) throw new NBTParseException(this, key, "Doesn't exist in NBT");
        if (!(tag.get(key) instanceof StringTag t))
            throw new NBTParseException(this, key, String.format(
                    "Expected type int, got %s", getTagName(tag.get(key))
            ));

        return t.getValue();
    }

    public CompoundTag getCompound(String key) throws NBTParseException {
        if (!tag.containsKey(key)) throw new NBTParseException(this, key, "Doesn't exist in NBT");
        if (!(tag.get(key) instanceof CompoundTag t))
            throw new NBTParseException(this, key, String.format(
                    "Expected type Compound, got %s", getTagName(tag.get(key))
            ));

        return t;
    }

    public <T extends Tag<?>> ListTag<T> getList(String key, Class<T> neededType) throws NBTParseException {
        if (!tag.containsKey(key)) {
            throw new NBTParseException(this, key, "Doesn't exist in NBT");
        }

        Tag<?> rawTag = tag.get(key);

        if (!(rawTag instanceof ListTag<?> listTag)) {
            throw new NBTParseException(this, key, String.format(
                    "Expected List<%s>, got %s", getTagClassName(neededType), getTagName(rawTag)
            ));
        }

        if (listTag.size() > 0 && listTag.getTypeClass() != neededType) {
            throw new NBTParseException(this, key, String.format(
                    "Expected List<%s>, got %s", getTagClassName(neededType), getTagName(listTag)
            ));
        }

        return (ListTag<T>) listTag;
    }

    public long[] getLongArray(String key) throws NBTParseException {
        if (!tag.containsKey(key)) throw new NBTParseException(this, key, "Doesn't exist in NBT");
        if (!(tag.get(key) instanceof LongArrayTag t))
            throw new NBTParseException(this, key, String.format(
                    "Expected type long[], got %s", getTagName(tag.get(key))
            ));

        return t.getValue();
    }
}
