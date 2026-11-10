package com.oliver.erydonthemelios.client.model;

import com.google.gson.JsonParser;
import com.oliver.erydonthemelios.client.model.SpiralStairCtmGeometry.Vertex;
import com.oliver.erydonthemelios.client.texturealias.TextureAliasResourcePack;
import net.minecraft.client.render.model.BakedQuadFactory;
import net.minecraft.client.render.model.BasicBakedModel;
import net.minecraft.client.render.model.ModelRotation;
import net.minecraft.client.render.model.json.JsonUnbakedModel;
import net.minecraft.client.resource.metadata.AnimationResourceMetadata;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteContents;
import net.minecraft.client.texture.SpriteDimensions;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.resource.DirectoryResourcePack;
import net.minecraft.resource.LifecycledResourceManagerImpl;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.ZipResourcePack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class TiledShapeCoverageTest {
    private static final Path NATIVE = Path.of("src/main/resources");

    @Test
    void allNativeAndOptionalPackVariantsReuseStockTexturesAndKeepThePlacedOwner() throws Exception {
        verify(null, 16);
        verifyOptional("ERYDON_TILED_OLDER_PACK", 64);
        verifyOptional("ERYDON_TILED_32X_PACK", 32);
        verifyOptional("ERYDON_TILED_64X_PACK", 64);
    }

    private static void verifyOptional(String name, int size) throws Exception {
        String pack = System.getenv(name);
        if (pack != null && !pack.isBlank()) verify(Path.of(pack), size);
    }

    private static void verify(Path pack, int size) throws Exception {
        List<ResourcePack> packs = new ArrayList<>();
        packs.add(new DirectoryResourcePack("themelios-native", NATIVE, true));
        if (pack != null) packs.add(TextureAliasResourcePack.wrapFamilyNamespaces(
                new ZipResourcePack(pack.getFileName().toString(), pack.toFile(), false)));
        try (var resources = new LifecycledResourceManagerImpl(ResourceType.CLIENT_RESOURCES, packs)) {
            var snapshot = SynapheiaService.publish(SynapheiaManifest.load(resources));
            Set<Identifier> stockTiles = new HashSet<>();
            int variants = 0;
            for (var asset : resources.findResources("blockstates", id ->
                    id.getNamespace().equals("themelios") && id.getPath().contains("_tiled_")).entrySet()) {
                String path = asset.getKey().getPath().substring("blockstates/".length()).replace(".json", "");
                Identifier block = new Identifier("themelios", path);
                String bank = "optifine/ctm/" + path.substring(0, path.indexOf("_tiled_"));
                Identifier stock = new Identifier("minecraft", bank + "/0");
                var rule = snapshot.groutRuleFor(block);
                assertNotNull(rule, path);
                assertEquals("themelios-native", rule.sourcePack());
                assertEquals(36, rule.tiles().size());
                assertEquals(SynapheiaRepeatSelection.STAGGERED_RANDOM, rule.selection());
                for (Direction face : Direction.values()) {
                    assertSame(rule, snapshot.repeatRuleFor(block, face, stock), path);
                }
                try (var reader = asset.getValue().getReader()) {
                    var blockstate = JsonParser.parseReader(reader).getAsJsonObject();
                    if (blockstate.has("multipart")) {
                        assertEquals(4, blockstate.getAsJsonArray("multipart").size(), path);
                        for (var part : blockstate.getAsJsonArray("multipart")) {
                            verifyComponent(resources, part.getAsJsonObject().getAsJsonObject("apply")
                                    .get("model").getAsString(), stock);
                        }
                    } else {
                        var states = blockstate.getAsJsonObject("variants");
                        assertEquals(Set.of("waterlogged=false", "waterlogged=true"), states.keySet());
                        for (var state : states.entrySet()) {
                            verifyComponent(resources, state.getValue().getAsJsonObject().get("model").getAsString(), stock);
                        }
                    }
                }
                for (Identifier tile : rule.tiles()) {
                    assertTrue(tile.getPath().startsWith(bank + "/"));
                    if (stockTiles.add(tile)) verifySprite(resources, tile, size);
                }
                var placed = new ModelIdentifier(block, "waterlogged=false");
                assertTrue(SynapheiaModelLoadingPlugin.ownsCtmModel(placed));
                assertInstanceOf(SynapheiaRepeatBakedModel.class, SynapheiaModelLoadingPlugin.wrapModel(
                        placed, new BasicBakedModel(List.of(), emptyFaces(), true, true, true, null, null, null), snapshot));
                assertInstanceOf(SynapheiaGroutPreviewModel.class, SynapheiaModelLoadingPlugin.wrapModel(
                        new ModelIdentifier(block, "inventory"),
                        new BasicBakedModel(List.of(), emptyFaces(), true, true, true, null, null, null), snapshot));
                variants++;
            }
            assertEquals(216, variants);
            assertEquals(54 * 36, stockTiles.size());
            for (Identifier sprite : SynapheiaGrout.maskIds()) {
                int groutSize = Integer.parseInt(sprite.getPath().split("/")[3]);
                verifySprite(resources, sprite, groutSize);
            }
        }
    }

    private static void verifyComponent(LifecycledResourceManagerImpl resources, String path, Identifier stock)
            throws IOException {
        var id = new Identifier(path);
        try (var reader = resources.getResource(id.withPath("models/" + id.getPath() + ".json"))
                .orElseThrow().getReader()) {
            var textures = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("textures");
            assertEquals(stock.toString(), textures.get("texture").getAsString());
            assertEquals(stock.toString(), textures.get("particle").getAsString());
        }
    }

    private static void verifySprite(LifecycledResourceManagerImpl resources, Identifier id, int size) throws IOException {
        try (var input = resources.getResource(id.withPath("textures/" + id.getPath() + ".png")).orElseThrow()
                .getInputStream()) {
            var image = ImageIO.read(input);
            assertNotNull(image, id.toString());
            assertEquals(size, image.getWidth(), id.toString());
            assertEquals(size, image.getHeight(), id.toString());
        }
    }

    @Test
    void actualCorniceAndCylinderQuadsProduceAlignedGroutInTheirPlacedProjection() throws IOException {
        var id = new Identifier("minecraft", "optifine/ctm/aganite/0");
        try (var contents = new SpriteContents(id, new SpriteDimensions(64, 64), new NativeImage(64, 64, false),
                AnimationResourceMetadata.EMPTY)) {
            Sprite stock = new Sprite(id, contents, 256, 256, 64, 64) { };
            for (String shape : List.of("cornice_small", "cornice_large", "cylinder_small", "cylinder_large")) {
                String group = shape.substring(0, shape.indexOf('_'));
                Path model = NATIVE.resolve("assets/erydon/models/block/" + group + "/" + shape + ".json");
                try (var reader = java.nio.file.Files.newBufferedReader(model)) {
                    var elements = JsonUnbakedModel.deserialize(reader).getElements();
                    int groutQuads = 0;
                    int stoneQuads = 0;
                    for (int yaw : new int[]{0, 90, 180, 270}) {
                        for (var element : elements) for (var side : element.faces.entrySet()) {
                            var quad = new BakedQuadFactory().bake(element.from, element.to, side.getValue(), stock,
                                    side.getKey(), ModelRotation.get(0, yaw), element.rotation, element.shade, id);
                            var data = quad.getVertexData();
                            List<Vertex> vertices = new ArrayList<>(4);
                            for (int i = 0; i < data.length; i += 8) {
                                vertices.add(new Vertex(Float.intBitsToFloat(data[i]), Float.intBitsToFloat(data[i + 1]),
                                        Float.intBitsToFloat(data[i + 2]), -1, 0, false, 0, 0, 0, 0, 0));
                            }
                            Direction face = quad.getFace();
                            for (var cell : SpiralStairCtmGeometry.split(face, vertices)) {
                                var partition = SynapheiaGrout.partition(cell.spriteVertices(face), 64, face, true);
                                for (var piece : partition.pieces()) {
                                    if (piece.grout()) {
                                        assertTrue(partition.orientation() >= 0, shape + " yaw=" + yaw + " face=" + face);
                                        groutQuads++;
                                    } else stoneQuads++;
                                }
                            }
                        }
                    }
                    assertTrue(groutQuads > 0, shape);
                    assertTrue(stoneQuads > 0, shape);
                }
            }
        }
    }

    private static EnumMap<Direction, List<net.minecraft.client.render.model.BakedQuad>> emptyFaces() {
        var faces = new EnumMap<Direction, List<net.minecraft.client.render.model.BakedQuad>>(Direction.class);
        for (Direction direction : Direction.values()) faces.put(direction, List.of());
        return faces;
    }
}
