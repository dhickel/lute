package io.mindspice.lute.procgenlab;

import static org.junit.jupiter.api.Assertions.*;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.graphics.GL20;
import io.mindspice.lute.engine.procgen.*;
import io.mindspice.lute.engine.procgen.GeneratedMap.Placement;
import io.mindspice.lute.engine.procgen.MapSettings.Preset;
import io.mindspice.lute.engine.procgen.ProcgenCatalog.Role;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@Tag("gl")
class LabInteractionTest {
    @TempDir Path temp;
    private final Path evidence = Path.of("procgen-lab/build/phase6-evidence").toAbsolutePath();
    private ProcgenCatalog catalog;
    private MovementProfile movement;
    private Path raw;
    private final Set<String> exteriors = new HashSet<>();

    @Test void interactiveLab() throws Throwable {
        Files.createDirectories(evidence);
        // No publication to the user's real raw maps; copy only the lab inputs, no game runtime assets.
        Path source = Path.of(System.getenv().getOrDefault("PROCGEN_LAB_TEST_RAW", "raw_assets")).toAbsolutePath();
        var dir = LabSession.findCatalog(source).getParent();
        raw = Files.createDirectory(temp.resolve("raw"));
        Files.createDirectories(raw.resolve("maps")); Files.createDirectory(raw.resolve("data"));
        var installed = raw.resolve(source.relativize(dir));
        try (var stream = Files.walk(dir)) {
            for (var file : stream.toList()) {
                var dest = installed.resolve(dir.relativize(file));
                if (Files.isDirectory(file)) { Files.createDirectories(dest); } else { Files.copy(file, dest); }
            }
        }
        Files.copy(source.resolve("data/player.json"), raw.resolve("data/player.json"));
        Files.copy(source.resolve("game.settings.json"), raw.resolve("game.settings.json"));
        var game = tools.jackson.databind.json.JsonMapper.builder().build().readTree(Files.readAllBytes(raw.resolve("game.settings.json")));
        String project = game.required("projectPath").asString(); Files.copy(source.resolve(project), raw.resolve(project));
        catalog = ProcgenCatalog.load(installed.resolve("catalog.json"));
        movement = MovementProfile.load(raw.resolve("data/player.json"), raw.resolve("game.settings.json"));
        var driver = new DesktopDriver(new ProcgenLab(raw, installed.resolve("catalog.json")), d -> {
            try { controls(d); measure(d); paletteTour(d); } catch (Exception e) { throw new RuntimeException(e); }
        });
        var config = ProcgenLab.window(); config.useVsync(false); config.setForegroundFPS(120); config.setIdleFPS(120);
        new Lwjgl3Application(driver, config);
        if (driver.failure.get() != null) { throw driver.failure.get(); }
    }

    private void controls(DesktopDriver d) throws Exception {
        d.waitLabel("status", "Validated");
        d.click("FOREST"); d.type("width", "64"); d.type("height", "512"); d.type("seed", "-4403");
        d.type("density", "0"); d.type("layout", "100"); d.click("generate"); d.waitLabel("effective", "Seed: -4403");
        String original = d.label("effective");
        var previous = d.live();
        d.type("seed", "-4404"); d.rejectReplacement(); d.waitLabel("status", "GL texture upload");
        assertEquals(original, d.label("effective")); assertEquals(previous, d.live());
        d.click("CITY"); d.waitLabel("knob", "Ward size");
        d.type("width", "63"); d.click("generate"); d.waitLabel("status", "[64,512]");
        assertEquals(original, d.label("effective"));
        d.type("width", "97"); d.type("height", "80"); d.type("density", "72"); d.type("layout", "61");
        d.type("seed", "-3109"); d.type("name", "snapshot");
        d.generateThenExport();
        d.waitLabel("effective", "Seed: -3109"); d.waitLabel("exportStatus", "Saved:");
        assertTrue(d.label("effective").contains("97 x 80"));
        assertTrue(d.label("effective").contains("72%    Layout: 61%"));
        // Snapshot was the old forest, despite the simultaneous city submission. Compare the complete public export.
        d.click("FOREST"); d.type("width", "64"); d.type("height", "512"); d.type("density", "0");
        d.type("layout", "100"); d.type("seed", "-4403"); d.click("generate"); d.waitLabel("effective", "Seed: -4403");
        d.type("name", "replay"); d.click("export"); d.waitLabel("exportStatus", "Saved: maps/replay/");
        assertEquals(-1, Files.mismatch(raw.resolve("maps/snapshot/snapshot.tmx"), raw.resolve("maps/replay/replay.tmx")));
        d.click("export"); d.waitLabel("exportStatus", "occupied");
        d.click("reroll"); String rolled = d.text("seed"); assertNotEquals("-4403", rolled); d.waitLabel("effective", "Seed: " + rolled);
        d.type("name", "lab-map");
    }

    private void measure(DesktopDriver d) throws Exception {
        var baseline = d.live();
        assertTrue(baseline.getOrDefault("textures", 0) >= 3, "Count actual map textures: " + baseline);
        int w = d.frame(() -> Gdx.graphics.getWidth()) - ControlPanel.WIDTH, h = d.frame(() -> Gdx.graphics.getHeight());
        String info = d.frame(() -> String.join("\n", Gdx.gl.glGetString(GL20.GL_RENDERER), Gdx.gl.glGetString(GL20.GL_VERSION),
            System.getProperty("os.name") + " " + System.getProperty("os.version"), "Java " + System.getProperty("java.version"),
            "window=" + Gdx.graphics.getWidth() + "x" + h + " map viewport=" + w + "x" + h, "catalog=" + catalog.revision()));
        var os = java.lang.management.ManagementFactory.getPlatformMXBean(com.sun.management.OperatingSystemMXBean.class);
        String cpu = System.getProperty("os.arch");
        if (Files.isReadable(Path.of("/proc/cpuinfo"))) {
            cpu = Files.readAllLines(Path.of("/proc/cpuinfo")).stream().filter(l -> l.startsWith("model name")).findFirst().orElse(cpu);
        }
        Files.writeString(evidence.resolve("host.txt"), info + "\n" + cpu + "\nRAM MiB=" + (os.getTotalMemorySize() >> 20)
            + "\n512x512, decoration 68, layout 55; vsync off, cap 120; 48 completed frames per sample (glFinish)\n");
        var csv = evidence.resolve("timings.csv");
        Files.writeString(csv, "preset,seed,gen_ms,prepare_ms,max_draw_during_submit_ms,view,draw_p50_ms,draw_p95_ms,interval_p95_ms,heap_used_mib,rss_mib\n");
        d.type("width", "512"); d.type("height", "512"); d.type("density", "68"); d.type("layout", "55");
        for (long seed : new long[]{1103, 2207, 3301}) {
            for (var p : Preset.values()) {
                String stem = p.name().toLowerCase(Locale.ROOT) + "-" + seed;
                d.click(p.name()); d.type("seed", Long.toString(seed)); d.resetMaxFrame(); d.click("generate");
                d.waitLabel("status", "Validated");
                assertTrue(d.label("effective").startsWith(p.name())); assertTrue(d.label("effective").contains("Seed: " + seed));
                var ms = java.util.regex.Pattern.compile("Validated in (\\d+) ms; preview (\\d+) ms").matcher(d.label("status"));
                assertTrue(ms.matches());
                String row = p + "," + seed + "," + ms.group(1) + "," + ms.group(2) + "," + d.resetMaxFrame() / 1e6;
                var overview = evidence.resolve(stem + "-overview.png"); d.capture(overview);
                var originalFit = viewportPixels(overview);
                d.click("overlay"); record(d, csv, row, "overview+collision");
                var collision = evidence.resolve(stem + "-overview-collision.png"); d.capture(collision);
                assertFalse(Arrays.equals(originalFit, viewportPixels(collision)), "Collision overlay must change the viewport");
                d.click("overlay"); d.wheel();
                var zoomed = temp.resolve("wheel.png"); d.capture(zoomed);
                assertFalse(Arrays.equals(originalFit, viewportPixels(zoomed)), "Wheel zoom must change the viewport");
                d.drag(w / 8, h / 8);
                var panned = temp.resolve("panned.png"); d.capture(panned);
                assertFalse(Arrays.equals(originalFit, viewportPixels(panned)), "Viewport must be off Fit before testing Fit");
                d.click("fit");
                var refitted = temp.resolve("refitted.png"); d.capture(refitted);
                assertArrayEquals(originalFit, viewportPixels(refitted), "Fit must restore the original map overview: " + stem);
                d.click("native");
                var map = MapGenerator.generate(catalog, movement, new MapSettings(p, seed, 512, 512, 68, 55));
                int world = 512 * catalog.cellSize();
                int[] center = target(map, world / 2);
                int cx = Math.clamp(center[0], (w + 1) / 2, world - (w + 1) / 2);
                int cy = Math.clamp(center[1], (h + 1) / 2, world - (h + 1) / 2);
                d.drag(world / 2 - cx, world / 2 - cy);
                int left = (int)Math.rint(cx - w * .5), top = (int)Math.rint(cy - h * .5);
                for (boolean overlay : new boolean[]{false, true}) {
                    if (overlay) { d.click("overlay"); record(d, csv, row, "native+collision"); }
                    var image = evidence.resolve(stem + (overlay ? "-native-collision.png" : "-native.png"));
                    d.capture(image); new NativeFrameOracle(map, left, top, w, h, overlay).compare(image);
                }
                d.click("overlay");
                assertEquals(baseline, d.live(), "Leaked after replacing " + stem);
            }
        }
        assertTrue(exteriors.size() >= 3, "Three different city exteriors shown: " + exteriors);
        Files.writeString(evidence.resolve("host.txt"), "live after replacements=" + baseline + "\npeak=" + d.peaks() + "\ncity exteriors=" + exteriors + "\n", StandardOpenOption.APPEND);
    }
    private void paletteTour(DesktopDriver d) throws Exception {
        var dir = Files.createDirectories(evidence.resolve("kits"));
        int w = d.frame(() -> Gdx.graphics.getWidth()) - ControlPanel.WIDTH, h = d.frame(() -> Gdx.graphics.getHeight());
        int mapW = 96 * catalog.cellSize(), mapH = 88 * catalog.cellSize();
        d.type("width", "96"); d.type("height", "88");
        for (var family : Preset.values()) {
            d.click(family.name());
            var kits = catalog.biomes(family);
            for (int i = 0; i < kits.size(); i++) {
                String id = kits.get(i);
                d.chooseKit(i);
                for (int seed : new int[]{1103, 2207, 3301}) {
                    d.type("seed", Integer.toString(seed)); d.click("generate"); d.waitLabel("status", "Validated");
                    assertTrue(d.label("effective").contains("/ " + id + " "), "kit selection: " + d.label("effective"));
                    String prefix = id + "-" + seed;
                    d.capture(dir.resolve(prefix + "-overview.png"));
                    var map = MapGenerator.generate(catalog, movement, new MapSettings(family, seed, 96, 88, 68, 55, id));
                    // Review an actual berth, encampment, front or glade rather than the arbitrary center cell.
                    var focus = map.objects().stream().filter(p -> Set.of("berth", "ship", "camp", "grave").contains(p.tile().use()))
                        .min(Comparator.comparingDouble(p -> Math.hypot(p.x() - mapW / 2., p.bottom() - mapH / 2.)));
                    int[] xy = focus.map(p -> new int[]{(int)p.x() + p.tile().width() / 2, (int)p.bottom() - p.tile().height() / 2})
                        .orElseGet(() -> target(map, mapW / 2));
                    int cx = Math.clamp(xy[0], (w + 1) / 2, mapW - (w + 1) / 2);
                    int cy = Math.clamp(xy[1], (h + 1) / 2, mapH - (h + 1) / 2);
                    d.click("native"); d.drag(mapW / 2 - cx, mapH / 2 - cy);
                    var image = dir.resolve(prefix + "-native.png");
                    d.capture(image);
                    new NativeFrameOracle(map, (int)Math.rint(cx - w * .5), (int)Math.rint(cy - h * .5), w, h, false).compare(image);
                }
            }
        }
    }
    private static void record(DesktopDriver d, Path file, String row, String view) throws Exception {
        double[] draw = new double[48], interval = new double[48];
        for (int i = 0; i < draw.length; i++) { var sample = d.times(); draw[i] = sample[0]; interval[i] = sample[1]; }
        Arrays.sort(draw); Arrays.sort(interval);
        var rt = Runtime.getRuntime();
        long rss = -1;
        if (Files.isRegularFile(Path.of("/proc/self/status"))) {
            rss = Files.readAllLines(Path.of("/proc/self/status")).stream().filter(l -> l.startsWith("VmRSS:"))
                .mapToLong(l -> Long.parseLong(l.split("\\s+")[1]) / 1024).findFirst().orElse(-1);
        }
        Files.writeString(file, String.format(Locale.ROOT, "%s,%s,%.3f,%.3f,%.3f,%d,%d%n", row, view, draw[23], draw[45], interval[45],
            (rt.totalMemory() - rt.freeMemory()) >> 20, rss), StandardOpenOption.APPEND);
    }
    private static int[] viewportPixels(Path png) throws Exception {
        var image = ImageIO.read(png.toFile());
        int width = image.getWidth() - ControlPanel.WIDTH;
        return image.getRGB(ControlPanel.WIDTH, 0, width, image.getHeight(), null, 0, width);
    }
    private int[] target(GeneratedMap map, int middle) {
        if (map.settings().preset() == Preset.CITY || map.settings().preset() == Preset.FOREST) {
            var candidates = map.objects().stream().filter(p -> p.tile().role() == Role.BUILDING || map.settings().preset() == Preset.FOREST).toList();
            Placement p = candidates.stream().min(Comparator.<Placement, Boolean>comparing(o -> exteriors.contains(o.tile().qualifiedId()))
                .thenComparingDouble(o -> Math.hypot(o.x() - middle, o.bottom() - middle))).orElseThrow();
            if (p.tile().role() == Role.BUILDING) { exteriors.add(p.tile().qualifiedId()); }
            return new int[]{(int)p.x() + p.tile().width() / 2, (int)p.bottom() - p.tile().height() / 2};
        }
        int cell = map.catalog().cellSize();
        var c = map.landmarks().stream().map(GeneratedMap.Landmark::cell)
            .min(Comparator.comparingDouble(k -> Math.hypot(k.x() * cell - middle, k.y() * cell - middle))).orElseThrow();
        return new int[]{c.x() * cell, c.y() * cell};
    }
}
