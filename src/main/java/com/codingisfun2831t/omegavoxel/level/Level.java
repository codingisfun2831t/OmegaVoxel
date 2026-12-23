package com.codingisfun2831t.omegavoxel.level;

import com.codingisfun2831t.omegavoxel.AABB;
import com.codingisfun2831t.omegavoxel.NBTCompoundHelper;
import com.codingisfun2831t.omegavoxel.NBTParseException;
import com.codingisfun2831t.omegavoxel.assets.data.Registries;
import com.codingisfun2831t.omegavoxel.entity.Entity;
import com.codingisfun2831t.omegavoxel.entity.EntityPlayer;
import com.codingisfun2831t.omegavoxel.entity.EntityRegistry;
import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.level.block.BlockContext;
import com.codingisfun2831t.omegavoxel.level.chunk.Chunk;
import net.querz.nbt.io.ParseException;
import net.querz.nbt.tag.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class Level {
    private static Logger logger = LoggerFactory.getLogger(Level.class);
    public static int CHUNK_SIZE = 16;
    private static int VERSION = 1;

    private int width;
    private int depth;
    private int height;
    private int xChunks;
    private int yChunks;
    private int zChunks;
    private Chunk[] chunks;
    private int[] lightDepths;

    private List<Entity> entityList = new ArrayList<>();

    private ArrayList<LevelListener> listeners = new ArrayList<>();

    private int getChunkIndex(int x, int y, int z) {
        return (y * zChunks + z) * xChunks + x;
    }

    private Random tickRandom;

    private void setupChunks() {
        this.xChunks = (width + CHUNK_SIZE - 1) / CHUNK_SIZE;
        this.yChunks = (height + CHUNK_SIZE - 1) / CHUNK_SIZE;
        this.zChunks = (depth + CHUNK_SIZE - 1) / CHUNK_SIZE;
        this.chunks = new Chunk[xChunks * yChunks * zChunks];

        for (int x = 0; x < xChunks; x++) {
            for (int y = 0; y < yChunks; y++) {
                for (int z = 0; z < zChunks; z++) {
                    this.chunks[getChunkIndex(x, y, z)] = new Chunk(
                            this,
                            x, y, z,
                            CHUNK_SIZE,
                            CHUNK_SIZE,
                            CHUNK_SIZE
                    );
                }
            }
        }
    }

    public Level(int width, int height, int depth) {
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.lightDepths = new int[width * depth];
        this.tickRandom = new Random();

        setupChunks();


        int surface = height / 2;
        setFullLayers(0, surface - 4, Block.STONE);
        setFullLayers(surface - 4, 3, Block.DIRT);
        setFullLayers(surface - 1, 1, Block.GRASS);
        calcLightDepths(0, 0, width, depth);

    }

    public Level(Registries regs, CompoundTag load) throws NBTParseException {
        NBTCompoundHelper tag = new NBTCompoundHelper("Level", load);

        if (!load.containsKey("Version"))
            throw new NBTParseException(tag, "Version", "No version, old format!");

        int ver = load.getInt("Version");
        if (ver > VERSION)
            throw new NBTParseException(tag, "Version", "Newer format! We are " + VERSION + " but this file is " + ver);

        this.width = tag.getInteger("Width");
        this.height = tag.getInteger("Height");
        this.depth = tag.getInteger("Depth");
        this.tickRandom = new Random();

        setupChunks();

        ListTag<CompoundTag> chunks = tag.getList("Chunks", CompoundTag.class);
        for (int i = 0; i < this.chunks.length; i++) {
            CompoundTag chunkTag = chunks.get(i);
            if (chunkTag == null) throw new NBTParseException(
                tag, "Chunks", "Expected " + this.chunks.length + ", got only" + chunks.size() + "!");

            int x = i % xChunks;
            int z = (i / xChunks) % zChunks;
            int y = i / (xChunks * zChunks);

            Chunk chunk = new Chunk(this, regs, x, y, z, CHUNK_SIZE, CHUNK_SIZE, CHUNK_SIZE, chunkTag);
            this.chunks[i] = chunk;
        }

        int entityCount = 0;
        if (load.containsKey("Entities") && load.get("Entities") instanceof ListTag<?> l) {
            ListTag<CompoundTag> entities = l.asTypedList(CompoundTag.class);

            for (int i = 0; i < entities.size(); i++) {
                CompoundTag entityTag = entities.get(i);
                if (entityTag == null) {
                    continue;
                }

                if (!(entityTag.containsKey("ID") && entityTag.get("ID") instanceof StringTag idTag)) {
                    logger.error("Entity index {} doesn't have a ID, skipping", i);
                    continue;
                }

                String id = idTag.getValue();
                Class<? extends Entity> clazz = EntityRegistry.getClassFromId(id);
                if (clazz == null) {
                    logger.error("Entity index {} has invalid id: {}", i, id);
                    continue;
                }

                Constructor<? extends Entity> constructor;
                try {
                    constructor = clazz.getDeclaredConstructor(Level.class);
                } catch (NoSuchMethodException e) {
                    logger.error("Entity index {} (id {}, class {}) doesn't have one-arg Level constructor, skipping", i, id, clazz.getSimpleName());
                    continue;
                }

                Entity ent;
                try {
                    ent = constructor.newInstance(this);
                } catch (InstantiationException e) {
                    logger.error("Abstract class entity!", e);
                    continue;
                } catch (IllegalAccessException e) {
                    logger.error("IllegalAccessException on entity, why?", e);
                    continue;
                } catch (InvocationTargetException e) {
                    logger.error("Entity constructor threw exception!", e);
                    continue;
                }

                ent.loadFromNBT(entityTag);
                spawnEntity(ent);
                entityCount++;
            }
        }

        this.lightDepths = new int[width * depth];
        calcLightDepths(0, 0, width, depth);
    }

    public CompoundTag getTag() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Version", VERSION);
        tag.putInt("Width", width);
        tag.putInt("Height", height);
        tag.putInt("Depth", depth);

        ListTag<CompoundTag> chunks = ListTag.createUnchecked(CompoundTag.class).asCompoundTagList();
        for (Chunk chunk : this.chunks) {
            chunks.add(chunk.getTag());
        }
        tag.put("Chunks", chunks);

        ListTag<CompoundTag> entities = ListTag.createUnchecked(CompoundTag.class).asCompoundTagList();

        for (Entity ent : entityList) {
            if (ent.getId().equals(EntityRegistry.getIdFromClass(EntityPlayer.class))) continue;

            CompoundTag entityTag = ent.getNBT();
            entityTag.putString("ID", ent.getId());
            entities.add(entityTag);
        }

        tag.put("Entities", entities);

        return tag;
    }

    public void calcLightDepths(int x0, int y0, int x1, int y1)
    {
        for (int x = x0; x < x0 + x1; x++)
        {
            for (int z = y0; z < y0 + y1; z++)
            {
                int oldDepth = lightDepths[x + z * width];
                int y = height - 1;

                while (y > 0 && getBlock(x, y, z) == null)
                {
                    y--;
                }

                lightDepths[x + z * width] = y;
                if (oldDepth != y)
                {
                    int yl0 = oldDepth < y ? oldDepth : y;
                    int yl1 = oldDepth > y ? oldDepth : y;


                    for (LevelListener l : listeners) {
                        l.lightColumnChanged(x, z, yl0, yl1);
                    }
                }
            }
        }
    }



    public int getWidth() {
        return width;
    }

    public int getDepth() {
        return depth;
    }

    public int getHeight() {
        return height;
    }

    public boolean inBounds(int x, int y, int z) {
        return x >= 0 && x < width &&
                y >= 0 && y < height &&
                z >= 0 && z < depth;
    }

    private Chunk getChunkForBlock(int x, int y, int z) {
        x /= CHUNK_SIZE;
        y /= CHUNK_SIZE;
        z /= CHUNK_SIZE;

        return this.chunks[getChunkIndex(x, y, z)];
    }

    public Block getBlock(int x, int y, int z) {
        if (!inBounds(x, y, z)) return null;

        Chunk chunk = getChunkForBlock(x, y, z);
        x %= CHUNK_SIZE;
        y %= CHUNK_SIZE;
        z %= CHUNK_SIZE;

        return chunk.getAt(x, y, z);
    }

    private void checkNeighborForEvent(int x, int y, int z, Block oldBlock, Block newBlock, int nx, int ny, int nz) {
        Block block = getBlock(nx, ny, nz);
        if (block == null) return;

        BlockContext ctx = new BlockContext(tickRandom, this, block,
                nx, ny, nz);
        block.neighborChanged(ctx, x, y, z, oldBlock, newBlock);
    }

    public void setBlock(int x, int y, int z, Block block) {
        if (!inBounds(x, y, z)) return;

        Chunk chunk = getChunkForBlock(x, y, z);

        int cx = x, cy = y, cz = z;
        cx %= CHUNK_SIZE;
        cy %= CHUNK_SIZE;
        cz %= CHUNK_SIZE;

        Block old = chunk.getAt(cx, cy, cz);
        chunk.setAt(cx, cy, cz, block);

        checkNeighborForEvent(x, y, z, old, block, x + 1, y, z);
        checkNeighborForEvent(x, y, z, old, block, x - 1, y, z);
        checkNeighborForEvent(x, y, z, old, block, x, y + 1, z);
        checkNeighborForEvent(x, y, z, old, block, x, y - 1, z);
        checkNeighborForEvent(x, y, z, old, block, x, y, z + 1);
        checkNeighborForEvent(x, y, z, old, block, x, y, z - 1);


        if (block != null) {
            BlockContext ctx = new BlockContext(tickRandom, this, block,
                    x, y, z);
            block.onPlaced(ctx);
        }
    }

    public void setFullLayers(int y, int size, Block b) {
        for (int currentY = y; currentY < y + size; currentY++) {
            int chunkY = currentY / CHUNK_SIZE;
            int chunkBlockY = currentY % CHUNK_SIZE;

            if (chunkY < 0 || chunkY >= yChunks) {
                continue;
            }

            for (int x = 0; x < xChunks; x++) {
                for (int z = 0; z < zChunks; z++) {
                    chunks[getChunkIndex(x, chunkY, z)].setFullLayer(chunkBlockY, b);
                }
            }
        }
    }


    public void addListener(LevelListener l) {
        listeners.add(l);
    }
    public void removeListener(LevelListener l) { listeners.remove(l);}

    public ArrayList<AABB> getCubes(AABB aABB) {
        ArrayList aABBs = new ArrayList();
        int x0 = (int)aABB.x0;
        int x1 = (int)(aABB.x1 + 1.0F);
        int y0 = (int)aABB.y0;
        int y1 = (int)(aABB.y1 + 1.0F);
        int z0 = (int)aABB.z0;
        int z1 = (int)(aABB.z1 + 1.0F);
        if(x0 < 0) {
            x0 = 0;
        }

        if(y0 < 0) {
            y0 = 0;
        }

        if(z0 < 0) {
            z0 = 0;
        }

        if(x1 > this.width) {
            x1 = this.width;
        }

        if(y1 > this.depth) {
            y1 = this.depth;
        }

        if(z1 > this.height) {
            z1 = this.height;
        }

        for(int x = x0; x < x1; ++x) {
            for(int y = y0; y < y1; ++y) {
                for(int z = z0; z < z1; ++z) {
                    if(this.getBlock(x, y, z) != null) {
                        aABBs.add(new AABB((float)x, (float)y, (float)z, (float)(x + 1), (float)(y + 1), (float)(z + 1)));
                    }
                }
            }
        }

        return aABBs;
    }



    public float getBrightness(int x, int y, int z)
    {
        float dark = 0.8F;
        float light = 1.0F;
        if (!inBounds(x, y, z))
        {
            return light;
        }
        else
        {
            return y < lightDepths[x + z * width] ? dark : light;
        }
    }

    public void spawnEntity(Entity ent) {
        entityList.add(ent);
    }
    public void removeEntity(Entity ent) {
        entityList.remove(ent);
    }

    public List<Entity> getEntityList() {
        return Collections.unmodifiableList(entityList);
    }

    public void tickMotion() {
        for (Entity ent : entityList) {
            ent.tickMotion();
        }
    }

    public void tick() {
        List<Entity> del = new ArrayList<>();
        for (Entity ent : entityList) {
            if (ent.deleted) del.add(ent);
            else ent.tick();
        }

        for (Entity delete : del) {
            entityList.remove(delete);
        }

        for (Chunk chunk : chunks) {
            if (chunk == null) return;

            for (int i = 0; i < 5; i++) {
                int x = tickRandom.nextInt(0, 16);
                int y = tickRandom.nextInt(0, 16);
                int z = tickRandom.nextInt(0, 16);
                Block block = chunk.getAt(x, y, z);
                if (block == null) continue;

                BlockContext ctx = new BlockContext(tickRandom, this, block,
                        chunk.x * CHUNK_SIZE + x, chunk.y * CHUNK_SIZE + y, chunk.z * CHUNK_SIZE + z);
                block.randomTick(ctx);
            }
        }
    }

    public Chunk getChunk(int x, int y, int z) {
        return this.chunks[getChunkIndex(x, y, z)];
    }

    public void chunkUpdate(Chunk chunk, int x, int y, int z) {
        x += chunk.x * chunk.width;
        y += chunk.y * chunk.height;
        z += chunk.z * chunk.depth;

        for (LevelListener listener : listeners) {
            listener.blockChanged(x, y, z);
        }
    }
}
