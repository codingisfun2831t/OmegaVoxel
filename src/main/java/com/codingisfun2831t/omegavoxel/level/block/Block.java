package com.codingisfun2831t.omegavoxel.level.block;

import com.codingisfun2831t.omegavoxel.Face;
import com.codingisfun2831t.omegavoxel.Translations;
import com.codingisfun2831t.omegavoxel.assets.Assets;
import com.codingisfun2831t.omegavoxel.assets.Textures;
import com.codingisfun2831t.omegavoxel.assets.data.Registries;
import com.codingisfun2831t.omegavoxel.assets.data.RegistryKey;
import com.codingisfun2831t.omegavoxel.level.Level;
import com.codingisfun2831t.omegavoxel.level.RenderPass;
import com.codingisfun2831t.omegavoxel.level.block.behaviors.*;
import com.codingisfun2831t.omegavoxel.level.block.model.BlockModel;
import com.codingisfun2831t.omegavoxel.level.block.model.BlockModelDef;
import com.codingisfun2831t.omegavoxel.level.block.model.Cube;
import com.codingisfun2831t.omegavoxel.level.block.model.CubeFace;
import com.codingisfun2831t.omegavoxel.rendering.BaseRenderer;
import com.codingisfun2831t.omegavoxel.ui.Color;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;

/**
 * Class for a block loaded from the registry on assets.
 */
public class Block {
    private static RegistryKey<BlockModelDef> UNKNOWN_MODEL = RegistryKey.of("unknown");
    public final RegistryKey<BlockDef> id;
    public final RegistryKey<BlockModelDef> modelReg;
    private BlockModel model;
    protected boolean hideInInventory = false;

    public RenderPass getRenderPass() {
        return renderPass;
    }

    protected RenderPass renderPass = RenderPass.NORMAL;

    private static Textures.Atlas textureAtlas = new Textures.Atlas("block", 16);
    private static final List<Block> blocksInInventory = new ArrayList<>();
    private List<BlockBehavior> behaviors;
    private static Map<RegistryKey<BlockDef>, Block> blocks = new HashMap<>();

    public static Block STONE, DIRT, GRASS, COBBLESTONE, OAK_LOG, PLANKS,
        SAND, GRAVEL, BEDROCK, GLASS;

    public static Block getBlock(RegistryKey<BlockDef> reg) {
        return blocks.get(reg);
    }
    public Block(Registries reg, RegistryKey<BlockDef> id) throws FileNotFoundException {
        this.id = id;

        BlockDef def = reg.BLOCKS.get(id);
        if (def == null) throw new FileNotFoundException("No block with ID " + id.toString() + " found.");

        hideInInventory = def.hideFromInv();
        renderPass = def.opaque() ? RenderPass.NORMAL : RenderPass.TRANSPARENT;
        if (!hideInInventory) blocksInInventory.add(this);

        RegistryKey<BlockModelDef> model = def.model();
        if (!reg.BLOCKMODELS.containsEntry(model)) model = UNKNOWN_MODEL;
        modelReg = model;

        this.model = new BlockModel(reg, modelReg);
        this.model.setAtlas(textureAtlas);

        if (def.behaviors() == null) {
            this.behaviors = new ArrayList<>();
        } else {
            this.behaviors = def.behaviors();
        }
    }

    public static void setup(Registries reg) throws FileNotFoundException {
        if (!reg.BLOCKMODELS.containsEntry(UNKNOWN_MODEL))
            throw new FileNotFoundException("No unknown model..");

        BlockBehaviorRegistry.registerBehaviors(reg);

        for (RegistryKey<BlockDef> def : reg.BLOCKS.getEntries()) {
            blocks.put(def, new Block(reg, def));
        }

        STONE = blocks.get(RegistryKey.of("stone"));
        DIRT = blocks.get(RegistryKey.of("dirt"));
        GRASS = blocks.get(RegistryKey.of("grass"));
        COBBLESTONE = blocks.get(RegistryKey.of("cobblestone"));
        OAK_LOG = blocks.get(RegistryKey.of("oak_log"));
        PLANKS = blocks.get(RegistryKey.of("planks"));
        SAND = blocks.get(RegistryKey.of("sand"));
        GRAVEL = blocks.get(RegistryKey.of("gravel"));
        BEDROCK = blocks.get(RegistryKey.of("bedrock"));
        GLASS = blocks.get(RegistryKey.of("glass"));
    }

    public static void generateAtlas(Textures tex, Assets assets) throws IOException {
        textureAtlas.generate(tex, assets);
    }

    public static List<Block> getBlocksInInventory() {
        return Collections.unmodifiableList(blocksInInventory);
    }

    private static final float YBRIGHT = 1.0f;
    private static final float ZBRIGHT = 0.8f;
    private static final float XBRIGHT = 0.6f;

    protected void renderFace(BaseRenderer r, int x, int y, int z, Cube cube, Face face, float b) {
        CubeFace cubeFace = cube.getFace(face);
        int tex = model.getTexture(cubeFace.texture());

        int u0 = (tex % textureAtlas.getAtlasSize()) * 16;
        int v1 = (tex / textureAtlas.getAtlasSize()) * 16;
        int u1 = u0 + 16;
        int v0 = v1 + 16;

        float x0 = x + (float)cube.from().x() / 16f;
        float y0 = y + (float)cube.from().y() / 16f;
        float z0 = z + (float)cube.from().z() / 16f;
        float x1 = x + (float)cube.to().x() / 16f;
        float y1 = y + (float)cube.to().y() / 16f;
        float z1 = z + (float)cube.to().z() / 16f;

        r.c(getFaceColor(cubeFace).brightness(
                switch (face) {
                    case Face.TOP, Face.BOTTOM -> YBRIGHT;
                    case Face.FRONT, Face.BACK -> ZBRIGHT;
                    case Face.RIGHT, Face.LEFT -> XBRIGHT;
                    default -> 1.0F;
                } * b
        ));

        switch (face) {
            case Face.FRONT:
                r.quadxyzuv(
                    x0, y0, z1, u0, v0,
                    x1, y0, z1, u1, v0,
                    x1, y1, z1, u1, v1,
                    x0, y1, z1, u0, v1);
                break;
            case Face.BACK:
                r.quadxyzuv(
                    x1, y0, z0, u0, v0,
                    x0, y0, z0, u1, v0,
                    x0, y1, z0, u1, v1,
                    x1, y1, z0, u0, v1);
                break;
            case Face.TOP:
                r.quadxyzuv(
                    x0, y1, z1, u0, v0,
                    x1, y1, z1, u1, v0,
                    x1, y1, z0, u1, v1,
                    x0, y1, z0, u0, v1);
                break;
            case Face.BOTTOM:
                r.quadxyzuv(
                    x0, y0, z0, u0, v0,
                    x1, y0, z0, u1, v0,
                    x1, y0, z1, u1, v1,
                    x0, y0, z1, u0, v1);
                break;
            case Face.RIGHT:
                r.quadxyzuv(
                    x1, y0, z1, u0, v0,
                    x1, y0, z0, u1, v0,
                    x1, y1, z0, u1, v1,
                    x1, y1, z1, u0, v1);
                break;
            case Face.LEFT:
                r.quadxyzuv(
                    x0, y0, z0, u0, v0,
                    x0, y0, z1, u1, v0,
                    x0, y1, z1, u1, v1,
                    x0, y1, z0, u0, v1);
                break;
        }
    }

    protected void renderCulledFace(Level l, BaseRenderer r, int x, int y, int z, Cube cube, Face face) {
        float b = 1.0F;
        CubeFace cubeFace = cube.getFace(face);
        if (l != null && cubeFace.cullface() != null) {
            Face cullFace = Face.fromString(cubeFace.cullface());

            int fx = cullFace.getX((int)x);
            int fy = cullFace.getY((int)y);
            int fz = cullFace.getZ((int)z);

            Block block = l.getBlock(fx, fy, fz);
            if (block != null && block.cullNeighborsFace(this, face)) return;

            b = l.getBrightness(fx, fy, fz);
        }

        renderFace(r, x, y, z, cube, face, b);
    }

    private void renderCube(Level l, BaseRenderer r, int x, int y, int z, Cube cube) {
        renderCulledFace(l, r, x, y, z, cube, Face.FRONT);
        renderCulledFace(l, r, x, y, z, cube, Face.BACK);
        renderCulledFace(l, r, x, y, z, cube, Face.TOP);
        renderCulledFace(l, r, x, y, z, cube, Face.BOTTOM);
        renderCulledFace(l, r, x, y, z, cube, Face.RIGHT);
        renderCulledFace(l, r, x, y, z, cube, Face.LEFT);
    }

    /**
     * Render this block.
     * @param l Level to check for cullable faces. If null, no faces will be culled.
     * @param r Renderer to render to
     * @param x X position.
     * @param y Y position.
     * @param z Z position.
     */
    public void render(Level l, BaseRenderer r, int x, int y, int z) {
        r.bind(textureAtlas.getAtlas());

        for (Cube cube : model.getCubes()) {
            renderCube(l, r, x, y, z, cube);
        }
    }

    protected final Color getFaceColor(CubeFace face) {
        Color tint = Color.WHITE;

        if (face.getTintIndex() != -1) {
            for (BlockBehavior behav : behaviors) {
                if (!(behav instanceof TintBehavior tintBehav)) continue;
                tint = tintBehav.getTint(face.getTintIndex());
            }
        }

        return tint;
    }

    public void randomTick(BlockContext ctx) {
        for (BlockBehavior behav : behaviors) {
            if (!(behav instanceof RandomTickBehavior tickBehavior)) continue;
            if (!(tickBehavior.tick(ctx))) break;
        }
    }

    public void neighborChanged(BlockContext ctx, int nx, int ny, int nz, Block old, Block newBlock) {
        for (BlockBehavior behav : behaviors) {
            if (!(behav instanceof NeighborChangedBehavior neighborChangedBehavior)) continue;
            if (!(neighborChangedBehavior.neighborChanged(ctx, nx, ny, nz, old, newBlock))) break;
        }
    }

    public void onPlaced(BlockContext ctx) {
        for (BlockBehavior behav : behaviors) {
            if (!(behav instanceof PlacedBehavior placedBehavior)) continue;
            if (!(placedBehavior.onPlaced(ctx))) break;
        }
    }


    public String getNameKey() {
        return "block." + id.id().namespace() + "." + id.id().path().replaceAll("/", ".");
    }

    public String getName() {
        return Translations.get(getNameKey());
    }

    public boolean cullNeighborsFace(Block neighbor, Face neighborFace) {
        if (this.renderPass == RenderPass.NORMAL) {
            return true;
        }

        return this == neighbor;
    }

    public static void bindAtlas(BaseRenderer r) {
        r.bind(textureAtlas.getAtlas());
    }
}
