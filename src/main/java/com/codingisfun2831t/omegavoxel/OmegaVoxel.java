package com.codingisfun2831t.omegavoxel;

import com.codingisfun2831t.omegavoxel.assets.Assets;
import com.codingisfun2831t.omegavoxel.assets.Textures;
import com.codingisfun2831t.omegavoxel.assets.data.Registries;
import com.codingisfun2831t.omegavoxel.assets.setup.Setup;
import com.codingisfun2831t.omegavoxel.entity.Entity;
import com.codingisfun2831t.omegavoxel.entity.EntityLiving;
import com.codingisfun2831t.omegavoxel.entity.EntityPlayer;
import com.codingisfun2831t.omegavoxel.entity.EntitySteve;
import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.level.Level;
import com.codingisfun2831t.omegavoxel.model.ModelBase;
import com.codingisfun2831t.omegavoxel.model.ModelPart;
import com.codingisfun2831t.omegavoxel.options.Options;
import com.codingisfun2831t.omegavoxel.rendering.*;
import com.codingisfun2831t.omegavoxel.ui.LayoutContext;
import com.codingisfun2831t.omegavoxel.ui.Screen;
import com.codingisfun2831t.omegavoxel.ui.UIRenderer;
import com.codingisfun2831t.omegavoxel.ui.screens.BlockSelectionScreen;
import com.codingisfun2831t.omegavoxel.ui.screens.HUD;
import com.codingisfun2831t.omegavoxel.ui.screens.MainMenuScreen;
import com.codingisfun2831t.omegavoxel.ui.screens.PauseMenu;
import net.querz.nbt.io.NBTUtil;
import net.querz.nbt.io.NamedTag;
import net.querz.nbt.tag.CompoundTag;
import org.joml.Vector3f;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Option;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static org.lwjgl.opengl.GL33.*;
import static org.lwjgl.glfw.GLFW.*;

/**
 * OmegaVoxel main class
 */
public class OmegaVoxel implements Runnable {
    //region Static members
    private static Logger logger;

    /**
     * Version (e.g. C0.2.0), "Unknown" if dev build or otherwise.
     */
    public static String VERSION;

    /**
     * Title: "OmegaVoxel" with version
     */
    public static final String TITLE;

    // Get version
    static {
        VERSION = "Unknown";

        String path = "/META-INF/maven/com.codingisfun2831t.omegavoxel/OmegaVoxel/pom.properties";

        try (InputStream stream = OmegaVoxel.class.getResourceAsStream(path)) {
            if (stream != null) {
                Properties props = new Properties();
                props.load(stream);

                String version = props.getProperty("version");
                if (version != null) {
                    VERSION = "C" + version;
                }
            }
        } catch (IOException e) {
            System.out.println("Error getting version:");
            e.printStackTrace();
        }

        TITLE = "OmegaVoxel " + VERSION;
    }
    //endregion
    //region Variables

    // window info
    private long window;

    private int width;
    private int height;

    // saved xywh for fulscreen
    private int savedX;
    private int savedY;
    private int savedW;
    private int savedH;

    // mouse
    private float mouseX;
    private float mouseY;
    private float deltaX = 0.0f;
    private float deltaY = 0.0f;
    private double lastX = 0.0f;
    private double lastY = 0.0f;
    private boolean firstMouse = true;

    // Rendering
    private Camera cam;
    private LevelRenderer levelRenderer;
    private ScaledResolution res;

    // Timers
    private Timer moveTimer;
    private Timer tickTimer;

    // Assets
    private Assets assets;
    private Textures textures;
    private int frames;
    private long _lastTime = System.currentTimeMillis();
    private HitResult hitResult = new HitResult();

    // UI
    private HUD hud = new HUD();
    private Screen currentScreen = null;
    private UIRenderer uiRenderer;

    // World
    private Level level;
    private EntityPlayer player;
    private boolean thirdPerson = false;

    // Options
    public Options options;
    private Path dataDir;

    @Option(names = {"--debug"})
    public boolean showDebugInfo = false;

    @Option(names = {"-d", "--dataDir"})
    String dataDirOption = "";

    private long startStartupTime = 0;

    private Registries registries;

    //endregion
    //region Accessors

    public Level getLevel() {
        return level;
    }

    public EntityPlayer getPlayer() {
        return player;
    }

    public HUD getHud() {
        return hud;
    }

    public Screen getCurrentScreen() {
        return currentScreen;
    }

    public Path getDataDir() {
        return dataDir;
    }

    public Registries getRegistries() {
        return registries;
    }
    //endregion
    //region Lifecycle
    public OmegaVoxel(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public static Path getDataDirectory(String appName) {
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            return Paths.get(System.getenv("APPDATA"), appName);
        }

        if (os.contains("mac")) {
            return Paths.get(
                    System.getProperty("user.home"),
                    "Library",
                    "Application Support",
                    appName
            );
        }

        String xdg = System.getenv("XDG_DATA_HOME");

        if (xdg != null && !xdg.isEmpty())
            return Paths.get(xdg, appName);

        return Paths.get(
                System.getProperty("user.home"),
                ".local",
                "share",
                appName
        );
    }

    // Main game running
    public void run() {
        startStartupTime = System.nanoTime();

        if (dataDirOption.isEmpty()) {
            dataDir = getDataDirectory("OmegaVoxel");
        } else {
            dataDir = Path.of(dataDirOption).normalize();
        }

        System.setProperty("GameDataFolder", dataDir.toString());
        logger = LoggerFactory.getLogger(OmegaVoxel.class);

        logger.info("{} starting up... ", TITLE);
        logger.info("Using data directory {}", dataDir.toString());

        try {
            if (!Files.exists(dataDir)) {
                try {
                    Files.createDirectories(dataDir);
                } catch (IOException e) {
                    throw new RuntimeException(
                            "Failed to create data directory! Does it have the right permissions?", e);
                }
            }

            levelDat = dataDir.resolve("level.dat").toFile();

            if (!(new Setup(dataDir).run())) {
                return;
            }

            mainLoop();
        } catch (Throwable e) {
            logger.error("{} has crashed!", TITLE, e);

            String report = CrashReport.generateCrashReport(this, e);
            System.out.println(report);
        }

    }

    private boolean unpaused() {
        if (level == null) return false;

        return currentScreen == null || !currentScreen.pausesGame();
    }

    public void close() {
        glfwSetWindowShouldClose(window, true);
    }

    //endregion
    //region UI
    private void updateUiRes() {
        res = new ScaledResolution(width, height, 2);
        resizeScreen(hud);
    }

    private void resizeScreen(Screen screen) {
        screen.getRoot().setBounds(res.getRectangle());

        OmegaVoxel me = this;
        screen.fixLayout(new LayoutContext() {
            @Override
            public int measureText(String text) {
                return me.uiRenderer.measureText(text);
            }
        });
    }

    public void navigateTo(Screen screen, boolean doInit) {
        currentScreen = screen;
        if (screen == null) {
            glfwSetInputMode(window, GLFW_CURSOR, GLFW_CURSOR_DISABLED);
            return;
        }


        glfwSetInputMode(window, GLFW_CURSOR, GLFW_CURSOR_NORMAL);

        currentScreen.game = this;
        if (doInit) currentScreen.init();
        resizeScreen(screen);
    }

    public void navigateTo(Screen screen) {
        navigateTo(screen, true);
    }
    //endregion
    //region Level
    private File levelDat;

    public void saveLevel() {
        if (level == null) return;

        logger.info("Saving level...");

        try {
            CompoundTag save = level.getTag();

            save.put("Player", player.getNBT());

            NBTUtil.write(save, levelDat);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        logger.info("Level saved successfully");
    }

    public void play() {
        logger.info("Loading world");
        if (levelDat.exists()) {
            try {
                NamedTag named = NBTUtil.read(levelDat);
                if (!(named.getTag() instanceof CompoundTag root)) {
                    throw new RuntimeException("Root tag is not compound.");
                }

                NBTCompoundHelper nbt = new NBTCompoundHelper("Level", root);

                CompoundTag playerTag = nbt.getCompound("Player");

                this.level = new Level(registries, root);

                this.player = new EntityPlayer(level);
                this.player.loadFromNBT(playerTag);
                this.level.spawnEntity(player);
                logger.info("Level loaded! {} entities", level.getEntityList().size());
            } catch (IOException | NBTParseException e) {
                throw new RuntimeException(e);
            }
        } else {
            logger.info("level.dat is non-existent, creating new level");
            this.level = new Level(128, 128, 128);
            this.player = new EntityPlayer(level);
            this.level.spawnEntity(player);
            this.player.resetPos();

            saveLevel();
        }

        this.levelRenderer.setLevel(level);
        this.navigateTo(null);
        this.hud.setPlayer(player);
    }

    public void quitLevel() {
        this.level = null;
        this.levelRenderer.setLevel(null);
        this.navigateTo(new MainMenuScreen());
        this.hud.setPlayer(null);
        System.gc();
    }
    //endregion
    //region Game Loop
    private void mainLoop() {
        logger.info("Setting up core systems...");


        // Setup window
        glfwInit();
        glfwWindowHint(GLFW_DEPTH_BITS, 24);
        window = glfwCreateWindow(width, height, TITLE, 0, 0);

        // Setup GL
        glfwMakeContextCurrent(window);
        GL.createCapabilities();

        // Load options
        this.options = new Options(dataDir);
        try {
            this.options.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        if (!options.vSyncOption.getValue()) glfwSwapInterval(0);

        // Registries
        this.registries = new Registries();

        logger.info("Loading registries...");

        try {
            registries.loadFromResources("data");
        } catch (IOException | URISyntaxException e) {
            throw new RuntimeException(e);
        }

        registries.logRegistries(logger);

        try {
            Block.setup(registries);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }

        // Create/get other classes
        this.cam = new Camera(options);
        this.moveTimer = new Timer(60);
        this.tickTimer = new Timer(20);
        this.assets = new Assets(dataDir);
        this.textures = new Textures(assets);
        this.uiRenderer = new UIRenderer(this.textures);
        this.levelRenderer = new LevelRenderer(options);
        ModelPart.compileShaders();
        ModelBase.setupModels(textures);

        // Atlases
        try {
            Block.generateAtlas(textures, assets);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // UI
        logger.info("Setting up UI...");
        this.hud.game = this;
        this.hud.init();

        updateUiRes();
        this.navigateTo(new MainMenuScreen());


        logger.info("Setting up display...");

        mouseX = 0;
        mouseY = 0;

        // events
        glfwSetFramebufferSizeCallback(window, this::onWindowResize);
        glfwSetCursorPosCallback(window, this::cursorMove);
        glfwSetKeyCallback(window, this::keyEvent);
        glfwSetScrollCallback(window,this::scroll);
        glfwSetMouseButtonCallback(window, this::mouseClick);

        // Display
        glfwShowWindow(window);
        glfwFocusWindow(window);

        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL);
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);
        glFrontFace(GL_CCW);
        glAlphaFunc(GL_GREATER, 0.5f);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        // Loop
        logger.info("We're ready! Started in {} milliseconds",  (System.nanoTime() - startStartupTime) / 1e6);
        while (!glfwWindowShouldClose(window)) {
            RenderChunk.updatesThisFrame = 0;

            // Setup
            glClearColor(0.47f, 0.63f, 0.80f, 1.0f);
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            // Update
            int ticks = moveTimer.update();
            for (int i = 0; i < ticks; i++) {
                if (unpaused()) {
                    player.input(window);
                    level.tickMotion();
                }
            }

            ticks = tickTimer.update();
            for (int i = 0; i < ticks; i++) {
                if (unpaused()) {
                    level.tick();
                }
            }

            // Move camera if not paused
            if (unpaused()) {
                float t = moveTimer.getPartialTick();

                float x = player.xo + (player.x - player.xo) * t;
                float y = player.yo + (player.y - player.yo) * t;
                float z = player.zo + (player.z - player.zo) * t;

                cam.position = player.getInterpolatedPosition(t);
                cam.position.y += player.eyeHeight;
                cam.yaw = player.yaw;
                cam.pitch = player.pitch;

                float maxReach = 5f;
                Vector3f origin = cam.position;
                Vector3f dir = cam.getDirection();

                hitResult.hitEntity = null;
                Raycast.raycast(origin, dir, maxReach, level, hitResult);

                float bestDist = (hitResult.type == HitResult.HitType.NONE) ? maxReach : hitResult.hitDistance;
                float sqrDist = bestDist * bestDist;

                Entity closestEntity = null;
                for (Entity entity : level.getEntityList()) {
                    if (origin.distanceSquared(entity.x, entity.y, entity.z) > sqrDist + 4f) {
                        continue;
                    }

                    if (entity instanceof EntityPlayer) continue;

                    float hitDist = Raycast.rayIntersectAABB(
                            origin.x, origin.y, origin.z,
                            dir.x, dir.y, dir.z,
                            entity.bb,
                            bestDist
                    );

                    if (hitDist >= 0f && hitDist < bestDist) {
                        bestDist = hitDist;
                        sqrDist = bestDist * bestDist;
                        closestEntity = entity;
                    }
                }

                if (closestEntity != null) {
                    hitResult.type = HitResult.HitType.ENTITY;
                    hitResult.hitEntity = closestEntity;
                    hitResult.hitDistance = bestDist;
                    hitResult.hitFace = Face.NONE;
                }

                if (thirdPerson)
                    cam.position = Raycast.raycast(cam.position, cam.getDirection().negate(), 5, level, null);
            }


            // render level
            if (level != null) {
                cam.setup(width, height);

                glEnable(GL_DEPTH_TEST);
                glEnable(GL_CULL_FACE);
                glEnable(GL_ALPHA_TEST);
                levelRenderer.render(cam, moveTimer.getPartialTick(), unpaused(), thirdPerson, showDebugInfo);
                levelRenderer.drawSelectionBox(cam, hitResult);
            }

            // render UI
            this.uiRenderer.begin(res);
            if (level != null) hud.render(uiRenderer);
            if (currentScreen != null) currentScreen.render(uiRenderer);
            this.uiRenderer.end();

            // finish
            glfwSwapBuffers(window);
            glfwPollEvents();

            frames++;

            long currentTime = System.currentTimeMillis();
            if (currentTime >= this._lastTime + 1000L) {
                this._lastTime = currentTime;
                hud.setDebug(String.format(Translations.get("debug.mainText"), TITLE, frames, RenderChunk.totalUpdates));
                this.frames = 0;
                RenderChunk.totalUpdates = 0;
            }
        }

        saveLevel();
        glfwDestroyWindow(window);
        glfwTerminate();
        try {
            this.options.save();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        BoxVBOs.destroy();
    }
    //endregion
    //region Event Handlers
    private void onWindowResize(long window, int width, int height) {
        this.width = width;
        this.height = height;

        glViewport(0, 0, width, height);
        updateUiRes();

        resizeScreen(hud);
        if (currentScreen != null) resizeScreen(currentScreen);
    }

    private void cursorMove(long window, double x, double y) {
        if (firstMouse) {
            lastX = x;
            lastY = y;
            firstMouse = false;
        }

        deltaX = (float) (x - lastX);
        deltaY = (float) (lastY - y);

        lastX = x;
        lastY = y;

        mouseX = (float) x / res.scale;
        mouseY = (float) y / res.scale;

        if (currentScreen != null) {
            currentScreen.mouseMove((int) mouseX , (int) mouseY);
        }

        if (unpaused()) {
            player.turnMouse(deltaX, deltaY);
        }
    }

    private void keyEvent(long windowHandle, int key, int scancode, int action, int mods) {
        if (action != GLFW_PRESS) return;

        // Check if the Escape key was pressed
        if (level != null) {
            switch (key) {
                case GLFW_KEY_ESCAPE:
                    if (currentScreen != null && currentScreen.pausesGame()) {
                        navigateTo(null);
                    }
                    else {
                        navigateTo(new PauseMenu());
                    }

                    break;
                case GLFW_KEY_R: player.resetPos();  break;
                case GLFW_KEY_G:
                    EntitySteve steve = new EntitySteve(level);
                    steve.setPos(player.x, player.y + 5.0F, player.z);
                    level.spawnEntity(steve);
                    break;
                case GLFW_KEY_1: player.selectedSlot = 0; break;
                case GLFW_KEY_2: player.selectedSlot = 1; break;
                case GLFW_KEY_3: player.selectedSlot = 2; break;
                case GLFW_KEY_4: player.selectedSlot = 3; break;
                case GLFW_KEY_5: player.selectedSlot = 4; break;
                case GLFW_KEY_6: player.selectedSlot = 5; break;
                case GLFW_KEY_7: player.selectedSlot = 6; break;
                case GLFW_KEY_8: player.selectedSlot = 7; break;
                case GLFW_KEY_9: player.selectedSlot = 8; break;
                case GLFW_KEY_B:
                    if (currentScreen instanceof BlockSelectionScreen) {
                        navigateTo(null);
                    } else if (currentScreen == null) {
                        navigateTo(new BlockSelectionScreen());
                    }

                    break;
                case GLFW_KEY_F3:
                    showDebugInfo = !showDebugInfo;
                    break;
                case GLFW_KEY_F5:
                    thirdPerson = !thirdPerson;
                    break;
            }
        }

        switch (key) {
            case GLFW_KEY_F11:
                toggleFullscreen();
                break;
        }
    }

    private void scroll(long window, double x, double y) {
        if (player == null) return;

        player.selectedSlot -= y;
        if (player.selectedSlot < 0) player.selectedSlot = 9 + player.selectedSlot;
        if (player.selectedSlot > 8) player.selectedSlot = (player.selectedSlot - 9) % 9;
    }

    private static AABB placeBlockAABB = new AABB(0, 0, 0, 0, 0, 0);
    private void mouseClick(long windowHandle, int button, int action, int mods) {
        if (currentScreen != null) {
            if (action == GLFW_PRESS) {
                currentScreen.mouseDown((int) mouseX, (int) mouseY, button);
            } else if (action == GLFW_RELEASE) {
                currentScreen.mouseUp((int) mouseX, (int) mouseY, button);
            }

            return;
        }

        if (action == GLFW_PRESS && level != null) {
            if (hitResult.type == HitResult.HitType.BLOCK) {
                switch (button) {
                    case GLFW_MOUSE_BUTTON_LEFT:
                        level.setBlock(
                                hitResult.blockPos.x,
                                hitResult.blockPos.y,
                                hitResult.blockPos.z,
                                null
                        );

                        break;

                    case GLFW_MOUSE_BUTTON_RIGHT:
                        int fx = hitResult.hitFace.getX(hitResult.blockPos.x);
                        int fy = hitResult.hitFace.getY(hitResult.blockPos.y);
                        int fz = hitResult.hitFace.getZ(hitResult.blockPos.z);

                        if (level.getBlock(fx, fy, fz) != null) break;

                        placeBlockAABB.set(fx, fy, fz, fx+1.0F, fy+1.0F, fz+1.0F);
                        if (player.bb.intersects(placeBlockAABB)) break;

                        level.setBlock(fx, fy, fz, player.hotbar[player.selectedSlot]);
                        break;
                }
            } else if (hitResult.type == HitResult.HitType.ENTITY && button == GLFW_MOUSE_BUTTON_LEFT) {
                if (hitResult.hitEntity instanceof EntityLiving living) {
                    living.hit(cam);
                }
            }

        }
    }
    //endregion

    //region Stats
    public int getStatChunksRendered() {
        return levelRenderer.statChunksRendered;
    }

    public int getStatChunksBuilt() {
        return levelRenderer.statChunksBuilt;
    }

    public int getChunkCount() {
        return levelRenderer.getChunkCount();
    }
    //endregion

    //region Fullscreen
    public long getMonitorContainingWindow() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer wx = stack.mallocInt(1);
            IntBuffer wy = stack.mallocInt(1);
            IntBuffer ww = stack.mallocInt(1);
            IntBuffer wh = stack.mallocInt(1);

            glfwGetWindowPos(window, wx, wy);
            glfwGetWindowSize(window, ww, wh);

            int winX = wx.get(0);
            int winY = wy.get(0);
            int winW = ww.get(0);
            int winH = wh.get(0);

            PointerBuffer monitors = glfwGetMonitors();
            long bestMonitor = glfwGetPrimaryMonitor();
            if (monitors == null) {
                return bestMonitor;
            }

            IntBuffer mx = stack.mallocInt(1);
            IntBuffer my = stack.mallocInt(1);
            long bestOverlap = 0L;

            for (int i = monitors.position(); i < monitors.limit(); i++) {
                long monitor = monitors.get(i);
                glfwGetMonitorPos(monitor, mx, my);
                GLFWVidMode mode = glfwGetVideoMode(monitor);
                if (mode == null) {
                    continue;
                }

                int monX = mx.get(0);
                int monY = my.get(0);

                int overlapW = Math.max(0, Math.min(winX + winW, monX + mode.width()) - Math.max(winX, monX));
                int overlapH = Math.max(0, Math.min(winY + winH, monY + mode.height()) - Math.max(winY, monY));
                long overlap = (long) overlapW * overlapH;

                if (overlap > bestOverlap) {
                    bestOverlap = overlap;
                    bestMonitor = monitor;
                }
            }

            return bestMonitor;
        }
    }

    public boolean isFullscreen() {
        return glfwGetWindowMonitor(window) != MemoryUtil.NULL;
    }

    public void fullscreen(boolean fullscreen) {
        boolean currentlyFullscreen = isFullscreen();
        if (!currentlyFullscreen && fullscreen) {
            long monitor = getMonitorContainingWindow();
            if (monitor == MemoryUtil.NULL) {
                return;
            }
            GLFWVidMode mode = glfwGetVideoMode(monitor);
            if (mode == null) {
                return;
            }

            try (MemoryStack stack = MemoryStack.stackPush()) {
                IntBuffer x = stack.mallocInt(1);
                IntBuffer y = stack.mallocInt(1);
                IntBuffer w = stack.mallocInt(1);
                IntBuffer h = stack.mallocInt(1);

                glfwGetWindowPos(window, x, y);
                glfwGetWindowSize(window, w, h);

                savedX = x.get(0);
                savedY = y.get(0);
                savedW = w.get(0);
                savedH = h.get(0);
            }

            glfwSetWindowMonitor(window, monitor, 0, 0, mode.width(), mode.height(), mode.refreshRate());
        } else if (currentlyFullscreen && !fullscreen) {
            glfwSetWindowMonitor(window, MemoryUtil.NULL, savedX, savedY, savedW, savedH, 0);
        }
    }

    public void toggleFullscreen() {
        fullscreen(!isFullscreen());
    }

    //endregion
    public static void main(String[] args) {
        int exitCode = new CommandLine(new OmegaVoxel(800, 600)).execute(args);
        System.exit(exitCode);
    }
}