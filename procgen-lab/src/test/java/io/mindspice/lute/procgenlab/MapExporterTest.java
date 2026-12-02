package io.mindspice.lute.procgenlab;

import io.mindspice.lute.engine.procgen.*;
import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.Executors;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Element;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;

class MapExporterTest {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    @TempDir Path temp;
    private Path raw, revision;
    private ProcgenCatalog catalog;
    private MovementProfile movement;

    @BeforeEach void fixture() throws Exception {
        raw = Files.createDirectory(temp.resolve("raw"));
        Files.createDirectory(raw.resolve("maps"));
        Files.createDirectory(raw.resolve("data"));
        Path conf = Path.of("core/src/test/resources/data-loader");
        Files.copy(conf.resolve("data/player.json"), raw.resolve("data/player.json"));
        var settings = (tools.jackson.databind.node.ObjectNode)JSON.readTree(Files.readAllBytes(conf.resolve("game.settings.json")));
        settings.put("soundPath", "audio/").put("musicPath", "audio/"); // Standard packer's raw-tree layout.
        Files.write(raw.resolve("game.settings.json"), JSON.writeValueAsBytes(settings));
        Files.writeString(raw.resolve("fixture.tiled-project"), """
            {"propertyTypes":[{"name":"PhysicObject","type":"class","useAs":["tile"],"members":[{"name":"atlasKey","type":"string"}]}]}
            """);
        installRevision(Path.of("core/src/test/resources/procgen/inputs"));
        movement = MovementProfile.load(raw.resolve("data/player.json"), raw.resolve("game.settings.json"));
    }
    private void installRevision(Path inputs) throws Exception {
        var receipt = new TreeMap<String, String>();
        try (var paths = Files.walk(inputs)) {
            for (var p : paths.filter(Files::isRegularFile).toList()) {
                if (p.getFileName().toString().equals("inventory.json")) { continue; }
                receipt.put(inputs.relativize(p).toString().replace('\\', '/'), sha(Files.readAllBytes(p)));
            }
        }
        byte[] inventory = JSON.writeValueAsBytes(receipt);
        revision = Files.createDirectories(raw.resolve("tilesets/lute-procgen").resolve(sha(inventory)));
        for (String file : receipt.keySet()) {
            Files.createDirectories(revision.resolve(file).getParent());
            Files.copy(inputs.resolve(file), revision.resolve(file));
        }
        Files.write(revision.resolve("inventory.json"), inventory);
        catalog = ProcgenCatalog.load(revision.resolve("catalog.json"));
    }
    private static String sha(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    private GeneratedMap forest(long seed, int density) {
        return MapGenerator.generate(catalog, movement, new MapSettings(MapSettings.Preset.FOREST, seed, 64, 70, density, 50));
    }
    private static Element xml(Path file) throws Exception {
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file.toFile()).getDocumentElement();
    }

    @Test void snapshotProjectsOnlyUsedSparseMembersAndCarriesNativeCollision() throws Exception {
        // A lightly dressed synthetic forest with a post but no speck: these share one external TSX.
        GeneratedMap map = null;
        for (int seed = 0; seed < 100; seed++) {
            var candidate = forest(seed, 1);
            if (candidate.objects().isEmpty()) { continue; }
            boolean speck = false;
            for (int y = 0; y < candidate.settings().height(); y++) {
                for (int x = 0; x < candidate.settings().width(); x++) {
                    var t = candidate.tile(GeneratedMap.Layer.DECOR, x, y);
                    speck |= t != null && t.name().equals("speck");
                }
            }
            if (!speck) { map = candidate; break; }
        }
        assertNotNull(map);
        Path file = MapExporter.export(map, raw, "grove");
        Path local = file.resolveSibling("objects");
        assertFalse(Files.exists(local.resolve("speck.png")));
        var projected = xml(local.resolve("things.tsx"));
        var tiles = projected.getElementsByTagName("tile");
        assertEquals("1", projected.getAttribute("tilecount"));
        assertEquals(1, tiles.getLength());
        var post = (Element)tiles.item(0);
        assertEquals("3", post.getAttribute("id"));
        assertEquals("PhysicObject", post.getAttribute("type"));
        // Compare the native definition, allowing only the intentionally rebased PNG source to change.
        ((Element)post.getElementsByTagName("image").item(0)).setAttribute("source", ".art/test/post.png");
        var source = (Element)xml(revision.resolve("things.tsx")).getElementsByTagName("tile").item(0);
        assertEquals(source.getElementsByTagName("property").getLength(), post.getElementsByTagName("property").getLength());
        for (String tag : List.of("property", "image", "object")) {
            var elements = source.getElementsByTagName(tag);
            for (int i = 0; i < elements.getLength(); i++) { assertTrue(elements.item(i).isEqualNode(post.getElementsByTagName(tag).item(i))); }
        }
        assertEquals(-1, Files.mismatch(local.resolve("post.png"), revision.resolve(".art/test/post.png")));
        var tmx = xml(file);
        var refs = tmx.getElementsByTagName("tileset");
        int postGid = 0;
        for (int i = 0; i < refs.getLength(); i++) {
            var ref = (Element)refs.item(i);
            String path = ref.getAttribute("source");
            if (path.endsWith("/bed.tsx")) { assertEquals(revision.resolve("bed.tsx"), file.resolveSibling(path).normalize()); }
            if (path.equals("objects/things.tsx")) { postGid = Integer.parseInt(ref.getAttribute("firstgid")) + 3; }
        }
        assertNotEquals(0, postGid);
        var objects = tmx.getElementsByTagName("object");
        assertEquals(map.objects().size(), objects.getLength());
        for (int i = 0; i < objects.getLength(); i++) {
            var obj = (Element)objects.item(i);
            var placed = map.objects().get(i);
            assertEquals(postGid, Integer.parseInt(obj.getAttribute("gid")));
            assertEquals(placed.x(), Double.parseDouble(obj.getAttribute("x")));
            assertEquals(placed.bottom(), Double.parseDouble(obj.getAttribute("y")));
        }
        assertEquals(JSON.readTree("""
            {"map_asset":"grove/grove.tmx","atlas_asset":"grove.atlas","start_music":"","music_assets":{},"sound_assets":{}}
            """), JSON.readTree(Files.readAllBytes(file.resolveSibling("grove.manifest.json"))));
        try (var paths = Files.walk(raw)) { assertFalse(paths.anyMatch(p -> p.toString().endsWith(".atlas"))); }
    }

    @Test void rejectsOccupiedEscapingAndStaleDestinationsWithoutPublishing() throws Exception {
        var map = forest(99, 80);
        Path outside = Files.createDirectory(temp.resolve("outside"));
        Path maps = raw.resolve("maps");
        Files.createDirectory(maps.resolve("existing"));
        Files.createSymbolicLink(maps.resolve("link"), outside);
        Files.createSymbolicLink(maps.resolve("dangling"), outside.resolve("nope"));
        for (var bad : List.of("", "../oops", "a/b", "x\\y", "NUL", "prn", "existing", "link", "dangling", "weapons", "weapons2")) {
            assertThrows(IOException.class, () -> MapExporter.export(map, raw, bad), bad);
        }
        Files.move(maps, raw.resolve("saved"));
        Files.createSymbolicLink(maps, outside);
        assertThrows(IOException.class, () -> MapExporter.export(map, raw, "newmap"));
        try (var paths = Files.list(outside)) { assertEquals(0, paths.count()); }
        Files.delete(maps);
        Files.move(raw.resolve("saved"), maps);
        Path old = MapExporter.export(map, raw, "original");
        byte[] bytes = Files.readAllBytes(old);
        var image = revision.resolve(".art/test/post.png");
        Files.writeString(image, "modified");
        assertTrue(assertThrows(IOException.class, () -> MapExporter.export(map, raw, "newmap")).getMessage().contains("SHA-256"));
        Files.delete(image);
        Files.createSymbolicLink(image, old);
        assertTrue(assertThrows(IOException.class, () -> MapExporter.export(map, raw, "newmap")).getMessage().contains("Symlink"));
        Files.writeString(revision.resolve("inventory.json"), "{}");
        assertTrue(assertThrows(IOException.class, () -> MapExporter.export(map, raw, "newmap")).getMessage().contains("revision"));
        assertFalse(Files.exists(maps.resolve("newmap")));
        assertArrayEquals(bytes, Files.readAllBytes(old));
    }

    @Test void targetMustSupportTheDisplayedGeometry() throws Exception {
        var map = forest(17, 90);
        assertFalse(map.objects().isEmpty());
        Path project = raw.resolve("fixture.tiled-project");
        byte[] original = Files.readAllBytes(project);
        Files.writeString(project, "{\"propertyTypes\":[]}");
        assertTrue(assertThrows(IOException.class, () -> MapExporter.export(map, raw, "grove")).getMessage().contains("PhysicObject"));
        Files.write(project, original);
        Path conf = raw.resolve("game.settings.json");
        var settings = (tools.jackson.databind.node.ObjectNode)JSON.readTree(Files.readAllBytes(conf));
        settings.put("unitScale", movement.unitScale() * 2);
        Files.write(conf, JSON.writeValueAsBytes(settings));
        assertTrue(assertThrows(IOException.class, () -> MapExporter.export(map, raw, "grove")).getMessage().contains("differ"));
        assertFalse(Files.exists(raw.resolve("maps/grove")));
    }

    @Test void rejectsStagedGidOverflowWithoutPublishingOrChangingOldExport() throws Exception {
        var old = MapExporter.export(forest(138, 80), raw, "original");
        byte[] original = Files.readAllBytes(old);
        // Both local IDs are legal independently, but reserving this sparse range after a sheet would set a transform bit.
        Path draft = Files.createDirectory(temp.resolve("edited-inputs"));
        try (var files = Files.walk(revision)) {
            for (var source : files.filter(Files::isRegularFile).toList()) {
                Path dest = draft.resolve(revision.relativize(source));
                Files.createDirectories(dest.getParent());
                Files.copy(source, dest);
            }
        }
        String huge = Integer.toString((1 << 28) - 2);
        Path tsx = draft.resolve("litter.tsx"), json = draft.resolve("catalog.json");
        Files.writeString(tsx, Files.readString(tsx).replace("id=\"42\"", "id=\"" + huge + "\""));
        Files.writeString(json, Files.readString(json).replace("\"localId\": 42", "\"localId\": " + huge));
        installRevision(draft);
        var map = forest(138, 80);
        assertTrue(assertThrows(IOException.class, () -> MapExporter.export(map, raw, "overflow")).getMessage().contains("GID space"));
        assertArrayEquals(original, Files.readAllBytes(old));
        assertFalse(Files.exists(raw.resolve("maps/overflow")));
        try (var paths = Files.list(raw)) { assertFalse(paths.anyMatch(p -> p.getFileName().toString().startsWith(".procgen-export-"))); }
    }

    @Test void concurrentExportNeverReplacesWinner() throws Exception {
        var a = forest(51, 0);
        var b = forest(105, 30);
        try (var threads = Executors.newFixedThreadPool(2)) {
            var results = threads.invokeAll(List.<java.util.concurrent.Callable<Boolean>>of(
                () -> tryPublish(a), () -> tryPublish(b)));
            assertNotEquals(results.getFirst().get(), results.getLast().get());
            var winner = results.getFirst().get() ? a : b;
            var replay = MapExporter.export(winner, raw, "again");
            assertEquals(-1, Files.mismatch(replay, raw.resolve("maps/race/race.tmx")));
        }
        Thread.currentThread().interrupt();
        try { assertThrows(java.io.InterruptedIOException.class, () -> MapExporter.export(a, raw, "cancelled")); }
        finally { Thread.interrupted(); }
        assertFalse(Files.exists(raw.resolve("maps/cancelled")));
        try (var paths = Files.list(raw)) { assertFalse(paths.anyMatch(p -> p.getFileName().toString().startsWith(".procgen-export-"))); }
    }
    private boolean tryPublish(GeneratedMap map) throws IOException {
        try { MapExporter.export(map, raw, "race"); return true; }
        catch (FileAlreadyExistsException expected) { return false; }
        catch (IOException e) { if (e.getMessage().contains("already occupied")) { return false; } throw e; }
    }
}
