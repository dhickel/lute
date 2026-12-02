package io.mindspice.lute.procgenlab;

import static org.junit.jupiter.api.Assertions.*;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import io.mindspice.lute.engine.procgen.*;
import io.mindspice.lute.engine.procgen.GeneratedMap.Placement;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.Comparator;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class FixturePreviewTest extends LabFixture {
    private static final MapSettings SETTINGS = new MapSettings(MapSettings.Preset.CAVE, 8103, 96, 96, 75, 62);
    private GeneratedMap map;
    private int left, top, rectX, rectY;

    @BeforeEach void nativeShapes() throws Exception {
        // Enlarge the synthetic post so its curves are distinguishable even at overview LOD.
        var draft = temp.resolve("draft");
        try (var files = Files.walk(revision)) {
            for (var source : files.toList()) { Files.copy(source, draft.resolve(revision.relativize(source))); }
        }
        Files.copy(draft.resolve(".art/test/porch-n.png"), draft.resolve(".art/test/post.png"), StandardCopyOption.REPLACE_EXISTING);
        Path tsx = draft.resolve("things.tsx");
        String group = """
            <objectgroup>
             <object id="1" type="pillar" x="2.5" y="1.5" width="28" height="20"><ellipse/></object>
             <object id="2" type="round" x="1" y="22" width="12" height="12"><ellipse/></object>
            </objectgroup>""";
        Files.writeString(tsx, Files.readString(tsx).replace("tilewidth=\"12\" tileheight=\"15\"", "tilewidth=\"31\" tileheight=\"35\"")
            .replace("post.png\" width=\"12\" height=\"15\"", "post.png\" width=\"31\" height=\"35\"")
            .replaceAll("(?s)<objectgroup>.*?</objectgroup>", group));
        installRevision(draft);
        map = MapGenerator.generate(catalog, movement, SETTINGS);
        int cell = catalog.cellSize(), mid = SETTINGS.width() * cell / 2;
        Placement post = map.objects().stream().filter(p -> p.tile().name().equals("post"))
            .min(Comparator.comparingDouble(p -> Math.hypot(p.x() - mid, p.bottom() - mid))).orElseThrow();
        left = (int)post.x(); top = (int)post.bottom() - post.tile().height();
        // Nearest synthetic stone wall: its unscaled angular fixture starts at tile-local (2, 3).
        double nearest = Double.POSITIVE_INFINITY;
        for (int y = 0; y < SETTINGS.height(); y++) {
            for (int x = 0; x < SETTINGS.width(); x++) {
                double distance = Math.hypot(x * cell - mid, y * cell - mid);
                if (distance < nearest && map.tile(GeneratedMap.Layer.WALL_CORE, x, y) != null) {
                    rectX = x * cell + 2; rectY = y * cell + 3; nearest = distance;
                }
            }
        }
        assertTrue(Double.isFinite(nearest), "expected an angular wall");
    }

    @Test void reducedMaskShowsOvalButFillsFoundationCorners() throws Exception {
        var preview = new Preview(map, new CatalogArt(catalog, map.settings()));
        double scale = (double)CatalogArt.LOD / catalog.cellSize();
        int stride = preview.overview.w();
        int x = (int)Math.round((left + 2.5) * scale), y = (int)Math.round((top + 1.5) * scale);
        int last = (int)Math.round((left + 30.5) * scale) - 1;
        // A rectangular fill would give both corner texels full coverage. Allow fractional edge coverage.
        assertTrue(Math.min(preview.mask[y * stride + x] & 255, preview.mask[y * stride + last] & 255) < 128);
        assertEquals(255, preview.mask[(int)((top + 11) * scale) * stride + (int)((left + 16) * scale)] & 255);
        int rectCorner = (int)Math.round(rectY * scale) * stride + (int)Math.round(rectX * scale);
        assertEquals(255, preview.mask[rectCorner] & 255);
    }

    @Tag("gl") @Test void framebufferSeparatesEllipseAndCircleFromAngularFoundation() throws Throwable {
        var driver = new DesktopDriver(new ProcgenLab(raw, revision.resolve("catalog.json")), d -> {
            try {
                d.waitLabel("status", "Validated");
                d.click(SETTINGS.preset().name()); d.type("width", "" + SETTINGS.width()); d.type("height", "" + SETTINGS.height());
                d.type("density", "" + SETTINGS.decoration()); d.type("layout", "" + SETTINGS.layout());
                d.type("seed", "" + SETTINGS.seed()); d.click("generate"); d.waitLabel("effective", "Seed: " + SETTINGS.seed());
                d.click("native");
                int w = d.frame(() -> Gdx.graphics.getWidth()) - ControlPanel.WIDTH, h = d.frame(() -> Gdx.graphics.getHeight());
                int vx = (int)Math.rint((SETTINGS.width() * catalog.cellSize() - w) * .5);
                int vy = (int)Math.rint((SETTINGS.height() * catalog.cellSize() - h) * .5);
                Path off = temp.resolve("art.png"), on = temp.resolve("overlay.png");
                d.capture(off); d.click("overlay"); d.capture(on);
                var art = ImageIO.read(off.toFile()); var overlay = ImageIO.read(on.toFile());
                int x = ControlPanel.WIDTH + left - vx, y = top - vy;
                // Coordinates come from the synthetic TSX above, not translated fixture metadata or the oracle.
                assertChanged(art, overlay, x + 16, y + 11, true);  // oval center
                assertChanged(art, overlay, x + 29, y + 11, true);  // near major-axis tip, outside an inscribed circle
                assertChanged(art, overlay, x + 3, y + 2, false);   // inside oval bounds, outside curve
                assertChanged(art, overlay, x + 7, y + 28, true);   // circle center
                assertChanged(art, overlay, x + 1, y + 22, false);  // circle corner
                assertChanged(art, overlay, ControlPanel.WIDTH + rectX - vx, rectY - vy, true);  // wall corner
                new NativeFrameOracle(map, vx, vy, w, h, true).compare(on);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
        new Lwjgl3Application(driver, ProcgenLab.window());
        if (driver.failure.get() != null) { throw driver.failure.get(); }
    }

    private static void assertChanged(BufferedImage off, BufferedImage on, int x, int y, boolean changed) {
        assertEquals(changed, off.getRGB(x, y) != on.getRGB(x, y), "overlay at " + x + "," + y);
    }
}
