package com.codingisfun2831t.omegavoxel.assets.data;

import com.codingisfun2831t.omegavoxel.level.block.BlockBehavior;
import com.codingisfun2831t.omegavoxel.level.block.BlockBehaviorRegistry;
import com.codingisfun2831t.omegavoxel.level.block.BlockDef;
import com.codingisfun2831t.omegavoxel.level.block.model.BlockModelDef;
import com.codingisfun2831t.omegavoxel.level.block.model.Pos;
import com.codingisfun2831t.omegavoxel.level.block.model.UVRect;
import com.codingisfun2831t.omegavoxel.ui.Color;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.*;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class Registries {
    private static Logger logger = LoggerFactory.getLogger(Registries.class);
    public final Registry<BlockDef> BLOCKS = new Registry<>("block", BlockDef.class);
    public final Registry<BlockModelDef> BLOCKMODELS = new Registry<>("blockmodel", BlockModelDef.class);
    public final Registry<BlockBehaviorRegistry.BehaviorFactory> BLOCKBEHAVIORS =
            new Registry<>("block_behavior", BlockBehaviorRegistry.BehaviorFactory.class);

    private record TagsList<T>(List<RegistryKey<T>> values) {}
    private Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Pos.class, new JsonDeserializer<Pos>() {
                @Override
                public Pos deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                    JsonArray array = json.getAsJsonArray();

                    if (array.size() < 3) {
                        throw new JsonParseException("Excepted at least 3 element for BlockModel Pos");
                    }

                    int x = array.get(0).getAsInt();
                    int y = array.get(1).getAsInt();
                    int z = array.get(2).getAsInt();

                    return new Pos(x, y, z);
                }
            })
            .registerTypeAdapter(UVRect.class, new JsonDeserializer<UVRect>() {
                @Override
                public UVRect deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                    JsonArray array = json.getAsJsonArray();

                    if (array.size() < 3) {
                        throw new JsonParseException("Excepted at least 3 element for BlockModel Pos");
                    }

                    int u0 = array.get(0).getAsInt();
                    int v0 = array.get(1).getAsInt();
                    int u1 = array.get(2).getAsInt();
                    int v1 = array.get(3).getAsInt();

                    return new UVRect(u0, v0, u1, v1);
                }
            })
            .registerTypeHierarchyAdapter(RegistryKey.class, new JsonDeserializer<RegistryKey>() {
                @Override
                public RegistryKey deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                    return RegistryKey.of(json.getAsString());
                }
            })
            .registerTypeHierarchyAdapter(TagKey.class, new JsonDeserializer<TagKey>() {
                @Override
                public TagKey deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                    return TagKey.of(json.getAsString());
                }
            })
            .registerTypeAdapter(BlockBehavior.class, new JsonDeserializer<BlockBehavior>() {
                @Override
                public BlockBehavior deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                    return BlockBehaviorRegistry.parse(Registries.this, json.getAsJsonObject(), GSON);
                }
            })
            .registerTypeAdapter(Color.class, (JsonDeserializer<Color>) (json, typeOfT, context) -> {
                if (!json.isJsonPrimitive()) {
                    throw new JsonParseException("Expected string or number for Color, got: " + json);
                }

                JsonPrimitive prim = json.getAsJsonPrimitive();
                if (prim.isNumber()) {
                    return new Color(prim.getAsInt());
                }

                String hex = prim.getAsString().trim();
                if (hex.startsWith("#")) {
                    hex = hex.substring(1);
                } else if (hex.startsWith("0x") || hex.startsWith("0X")) {
                    hex = hex.substring(2);
                }

                try {
                    int value = Integer.parseUnsignedInt(hex, 16);
                    boolean hasAlpha = hex.length() == 8;
                    if (!hasAlpha) value |= 0xFF000000;
                    return new Color(value);
                } catch (NumberFormatException e) {
                    throw new JsonParseException("Invalid hex color: " + prim.getAsString(), e);
                }
            })

            .create();

    private <T> void loadRegistryEntriesFromPath(Registry<T> reg, String namespace, Path path) throws IOException {
        path = path.resolve(reg.name);
        if (!Files.isDirectory(path)) {
            return;
        }

        try (Stream<Path> stream = Files.walk(path)) {
            Iterable<Path> jsonFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".json"))::iterator;

            for (Path filePath : jsonFiles) {
                Path relativePath = path.relativize(filePath);

                String relStr = relativePath.toString().replace("\\", "/");
                String name = relStr.substring(0, relStr.lastIndexOf('.'));

                try (Reader reader = Files.newBufferedReader(filePath)) {
                    T instance = GSON.fromJson(reader, reg.clazz);

                    reg.register(new RegistryKey<>(new Identifier(namespace, name)), instance);
                }
            }
        }
    }

    private <T> void loadRegistryTagsFromPath(Registry<T> reg, String namespace, Path path) throws IOException {
        path = path.resolve(reg.name);
        if (!Files.isDirectory(path)) {
            return;
        }

        try (Stream<Path> stream = Files.walk(path)) {
            Iterable<Path> jsonFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".json"))::iterator;

            for (Path filePath : jsonFiles) {
                Path relativePath = path.relativize(filePath);

                String relStr = relativePath.toString().replace("\\", "/");
                String name = relStr.substring(0, relStr.lastIndexOf('.'));

                try (Reader reader = Files.newBufferedReader(filePath)) {
                    Type listType = TypeToken.getParameterized(TagsList.class, reg.clazz).getType();
                    TagsList<T> instance = GSON.fromJson(reader, listType);

                    reg.addToTag(new TagKey<>(new Identifier(namespace, name)), instance.values);
                }
            }
        }
    }

    private <T> void loadRegistryFromPath(Registry<T> reg, String namespace, Path namespaceDir) throws IOException {
        loadRegistryEntriesFromPath(reg, namespace, namespaceDir);

        Path tagsDir = namespaceDir.resolve("tags");
        if (Files.isDirectory(tagsDir))
            loadRegistryTagsFromPath(reg, namespace, tagsDir);
    }

    /**
     * Load resources from a path. Path is expected to be a folder that has
     * namespaces in it (e.g. "omegavoxel"). In that there can be normal entries
     * for each registry (json!), and a tags directory containing directories
     * of registries and tags.
     *
     * <pre>
     * ROOT
     * |-- omegavoxel
     *     |-- tags
     *         |-- blocks
     *         |-- items
     *     |-- blocks
     *     |-- items
     * </pre>
     */
    public void loadFromPath(Path root) throws IOException {
        // all directories are namespaces
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(root, Files::isDirectory)) {
            for (Path namespaceDir : stream) {
                String namespace = namespaceDir.getFileName().toString().toLowerCase();
                if (namespace.startsWith(".")) continue;
                if (!namespace.matches("[a-z]+")) continue;

                logger.info("Loading assets from namespace \"{}\"", namespace);

                BlockBehaviorRegistry.registerBehaviors(this);
                loadRegistryFromPath(BLOCKS, namespace, namespaceDir);
                loadRegistryFromPath(BLOCKMODELS, namespace, namespaceDir);
            }
        }
    }
    public void loadFromResources(String dir) throws IOException, URISyntaxException {
        logger.info("Loading registry from resource folder: {}", dir);

        URL url = Thread.currentThread().getContextClassLoader().getResource(dir);

        if (url == null) {
            throw new IllegalArgumentException("Resource directory not found: " + dir);
        }

        URI uri = url.toURI();
        FileSystem fs = null;
        Path root;

        try {
            if ("jar".equals(uri.getScheme())) {
                try {
                    fs = FileSystems.getFileSystem(uri);
                } catch (FileSystemNotFoundException e) {
                    fs = FileSystems.newFileSystem(uri, Collections.emptyMap());
                }
                root = fs.getPath(dir);
            } else {
                root = Paths.get(uri); // unpacked
            }

            loadFromPath(root);

        } finally {
            if (fs != null && fs.isOpen()) {
                fs.close();
            }
        }
    }

    public static <R> void logRegistry(Logger logger, Registry<R> reg, Class<R> clazz) {
        logger.info("Registry {} with {} entries and {} tags loaded", reg.name, reg.countEntries(), reg.countTags());
    }

    public void logRegistries(Logger logger) {
        logRegistry(logger, BLOCKS, BlockDef.class);
        logRegistry(logger, BLOCKMODELS, BlockModelDef.class);
        logRegistry(logger, BLOCKBEHAVIORS, BlockBehaviorRegistry.BehaviorFactory.class);
    }
}

