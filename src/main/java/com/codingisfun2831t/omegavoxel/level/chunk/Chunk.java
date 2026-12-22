package com.codingisfun2831t.omegavoxel.level.chunk;

import com.codingisfun2831t.omegavoxel.NBTCompoundHelper;
import com.codingisfun2831t.omegavoxel.NBTParseException;
import com.codingisfun2831t.omegavoxel.assets.data.Registries;
import com.codingisfun2831t.omegavoxel.assets.data.RegistryKey;
import com.codingisfun2831t.omegavoxel.level.Level;
import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.level.block.BlockDef;
import net.querz.nbt.tag.CompoundTag;
import net.querz.nbt.tag.ListTag;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Chunk {
    private PackedIntArray data;
    private Block[] palette;
    private HashMap<Block, Integer> blockToID;

    public final Level level;

    public final int x;
    public final int y;
    public final int z;

    public final int width;
    public final int height;
    public final int depth;

    public Chunk(Level level, int x, int y, int z, int width, int height, int depth) {
        this.level = level;

        this.x = x;
        this.y = y;
        this.z = z;

        this.width = width;
        this.height = height;
        this.depth = depth;

        data = new PackedIntArray(width * height * depth, 1); // start with 1 bit
        palette = new Block[(int)Math.pow(2, data.bitsPerValue)];
        this.blockToID = new HashMap<>();
    }

    public Chunk(Level level, Registries regs, int x, int y, int z,  int width, int height, int depth, CompoundTag load) throws NBTParseException {
        this.level = level;

        this.x = x;
        this.y = y;
        this.z = z;

        this.width = width;
        this.height = height;
        this.depth = depth;

        NBTCompoundHelper tag = new NBTCompoundHelper("Chunk", load);

        long[] longs = tag.getLongArray("Blocks");
        int bits = tag.getInteger("Bits");
        try {
            data = new PackedIntArray(width * height * depth, bits, longs);
        } catch (IllegalArgumentException e) {
            throw new NBTParseException(tag, "Blocks", e.getMessage());
        }

        int version;
        try {
            version = tag.getInteger("Version");
        } catch (NBTParseException e) {
            version = 0;
        }
        ChunkUpdates.ChunkUpdate update = ChunkUpdates.updateFor(version);

        palette = new Block[(int)Math.pow(2, data.bitsPerValue)];
        this.blockToID = new HashMap<>();

        ListTag<CompoundTag> nbtPalette = tag.getList("Palette", CompoundTag.class);
        for (int i = 1; i < palette.length; i++) {
            CompoundTag block = i > nbtPalette.size() ? null : nbtPalette.get(i-1);
            if (block == null) break; // cant be any more now

            NBTCompoundHelper blockTag = new NBTCompoundHelper("ChunkPalleteBlock", block);

            String id = blockTag.getString("Name");
            if (update != null && update.blockMappings().containsKey(id))
                id = update.blockMappings().get(id);

            Block b = Block.getBlock(RegistryKey.of(id));
            if (b == null) throw new NBTParseException(blockTag, "Name", "Unknown name: " + id);

            palette[i] = b;
            blockToID.put(b, i);
        }
    }

    public CompoundTag getTag() {
        compress();

        CompoundTag tag = new CompoundTag();
        tag.putInt("Version", ChunkUpdates.CURRENT_VERSION);
        data.putInTag(tag, "Blocks");
        tag.putInt("Bits", data.bitsPerValue);

        ListTag<CompoundTag> palette = ListTag.createUnchecked(CompoundTag.class).asCompoundTagList();
        for (int i = 1; i < this.palette.length; i++) {
            if (this.palette[i] == null) break;

            CompoundTag block = new CompoundTag();
            block.putString("Name", this.palette[i].id.id().toString());
            palette.add(block);
        }
        tag.put("Palette", palette);

        return tag;
    }

    private int getBlockID(Block block) {
        if (blockToID.containsKey(block)) return blockToID.get(block);

        // find a new index
        for (int i = 1; i < palette.length; i++) {
            if (palette[i] == null) {
                palette[i] = block;
                blockToID.put(block, i);
                return i;
            }
        }

        // expand
        int i = 1 << data.bitsPerValue;
        data = data.expand();
        Block[] newPalette = new Block[1 << data.bitsPerValue];
        System.arraycopy(palette, 0, newPalette, 0, palette.length);
        palette = newPalette;

        palette[i] = block;
        blockToID.put(block, i);
        return i;
    }

    public void setFullLayer(int y, Block b) {
        int blockID = (b == null) ? 0 : getBlockID(b);
        if (y < 0 || y > height) return;

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                data.set(getBlockIndex(x, y, z), blockID);
            }
        }
    }

    private int getBlockIndex(int x, int y, int z) {
        return (y * depth + z) * width + x;
    }

    public Block getAt(int x, int y, int z) {
        return palette[data.get(getBlockIndex(x, y, z))];
    }

    public void setAt(int x, int y, int z, Block block) {
        int blockID = (block == null) ? 0 : getBlockID(block);
        data.set(getBlockIndex(x, y, z), blockID);
        level.chunkUpdate(this, x, y, z);
    }

    public void compress() {
        // 1. Single pass over data to find which IDs are actually used
        boolean[] contains = new boolean[palette.length];
        contains[0] = true; // Always reserve index 0 for air (null)
        for (int i = 0; i < data.size; i++) {
            contains[data.get(i)] = true;
        }

        // 2. Count active blocks (excluding index 0) to find max ID
        int maxNewId = 0;
        for (int i = 1; i < contains.length; i++) {
            if (contains[i]) maxNewId++;
        }

        int neededBits = PackedIntArray.minBits(maxNewId);
        Block[] newPalette = new Block[1 << neededBits];
        int[] remap = new int[palette.length]; // Faster & zero-boxing vs HashMap<Integer, Integer>

        blockToID.clear();
        int nextId = 1;
        for (int oldId = 1; oldId < contains.length; oldId++) {
            if (contains[oldId]) {
                Block block = palette[oldId];
                newPalette[nextId] = block;
                remap[oldId] = nextId;
                blockToID.put(block, nextId);
                nextId++;
            }
        }

        // 3. Remap existing data and assign the compressed array
        for (int i = 0; i < data.size; i++) {
            data.set(i, remap[data.get(i)]);
        }

        this.palette = newPalette;
        this.data = this.data.compress();
    }
}
