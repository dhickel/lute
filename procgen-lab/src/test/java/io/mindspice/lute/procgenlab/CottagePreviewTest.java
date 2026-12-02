package io.mindspice.lute.procgenlab;

import static org.junit.jupiter.api.Assertions.*;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import io.mindspice.lute.engine.procgen.*;
import java.nio.file.*;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Invoked twice by verify-cottage.sh. Measure the actual GL overlay, not catalog fixture metadata. */
@Tag("gl")
@EnabledIfEnvironmentVariable(named = "COTTAGE_CATALOG", matches = ".+")
class CottagePreviewTest {
    @Test void captureAndExportDisplayedCity() throws Throwable {
        Path catalog = Path.of(System.getenv("COTTAGE_CATALOG")).toRealPath();
        Path raw = catalog.getParent().getParent().getParent().getParent();
        assertFalse(raw.startsWith(Path.of("").toRealPath()), "Use disposable raw assets outside the checkout");
        String name = System.getenv("COTTAGE_NAME");
        assertTrue("cottage_old".equals(name) || "cottage_new".equals(name));
        Path evidence = Files.createDirectory(raw.getParent().resolve(name));
        var settings = new MapSettings(MapSettings.Preset.CITY, 8103, 112, 96, 43, 62);
        var map = MapGenerator.generate(ProcgenCatalog.load(catalog),
            MovementProfile.load(raw.resolve("data/player.json"), raw.resolve("game.settings.json")), settings);
        var driver = new DesktopDriver(new ProcgenLab(raw, catalog), d -> {
            try {
                d.waitLabel("status", "Validated");
                d.click("CITY"); d.type("seed", "" + settings.seed());
                d.type("width", "" + settings.width()); d.type("height", "" + settings.height());
                d.type("density", "" + settings.decoration()); d.type("layout", "" + settings.layout());
                d.click("generate"); d.waitLabel("effective", "Seed: " + settings.seed());
                capture(d, map, evidence);
                d.type("name", name); d.click("export"); d.waitLabel("exportStatus", "Saved: maps/" + name + "/");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        new Lwjgl3Application(driver, ProcgenLab.window());
        if (driver.failure.get() != null) { throw driver.failure.get(); }
    }

    private static void capture(DesktopDriver d, GeneratedMap map, Path dir) throws Exception {
        int w = d.frame(() -> Gdx.graphics.getWidth()) - ControlPanel.WIDTH, h = d.frame(() -> Gdx.graphics.getHeight());
        int cell = map.catalog().cellSize(), mapW = map.settings().width() * cell, mapH = map.settings().height() * cell;
        var rows = new ArrayList<String>();
        for (var p : map.objects()) {
            if (!"village-cottage".equals(p.tile().atlasKey())) { continue; }
            int x = (int)p.x(), bottom = (int)p.bottom(), iw = p.tile().width(), ih = p.tile().height();
            int cx = Math.clamp(x + iw / 2, (w + 1) / 2, mapW - (w + 1) / 2);
            int cy = Math.clamp(bottom - ih / 2, (h + 1) / 2, mapH - (h + 1) / 2);
            d.click("fit"); d.click("native"); d.drag(mapW / 2 - cx, mapH / 2 - cy);
            var off = dir.resolve(x + "-" + bottom + "-art.png");
            var on = dir.resolve(x + "-" + bottom + "-collision.png");
            d.capture(off); d.click("overlay"); d.capture(on); d.click("overlay");
            int left = (int)Math.rint(cx - w * .5), top = (int)Math.rint(cy - h * .5);
            new NativeFrameOracle(map, left, top, w, h, true).compare(on);
            var art = ImageIO.read(off.toFile());
            var overlay = ImageIO.read(on.toFile());
            int minX = iw, minY = ih, maxX = -1, maxY = -1, count = 0;
            for (int dy = 0; dy < ih; dy++) {
                for (int dx = 0; dx < iw; dx++) {
                    int u = ControlPanel.WIDTH + x - left + dx, v = bottom - ih - top + dy;
                    if (art.getRGB(u, v) == overlay.getRGB(u, v)) { continue; }
                    minX = Math.min(minX, dx); maxX = Math.max(maxX, dx);
                    minY = Math.min(minY, dy); maxY = Math.max(maxY, dy); count++;
                }
            }
            int width = maxX + 1 - minX, height = maxY + 1 - minY;
            assertTrue(count > 0); assertEquals(width * height, count, "Expected a filled foundation");
            // Tiled pixels: bottom-left placement anchor followed by measured world-space top-left XYWH.
            rows.add("%d %d %d %d %d %d".formatted(x, bottom, x + minX, bottom - ih + minY, width, height));
        }
        assertTrue(rows.size() >= 2, "Need repeated cottage placements");
        Files.write(dir.resolve("preview.xywh"), rows);
    }
}
