package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.GeneratedMap.*;
import static io.mindspice.lute.engine.procgen.ProcgenCatalog.*;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.SplittableRandom;

/** Synchronous, deterministic and graphics-independent. Independent calls share only immutable inputs. */
public final class MapGenerator {
    private MapGenerator() {}
    public static GeneratedMap generate(ProcgenCatalog catalog, MovementProfile player, MapSettings settings) {
        return new Build(catalog, player, settings).run();
    }

    private static final class Build {
        final ProcgenCatalog catalog;
        final MovementProfile player;
        final MapSettings settings;
        final Recipe recipe;
        final int w, h, cell;
        final int[][] layers;
        final int[] floor, core, edge, decor;
        final Topology topology;
        final List<Placement> objects = new ArrayList<>();
        final BitSet occupied = new BitSet();
        final SplittableRandom materials, lots, dressing;
        final boolean underground;

        Build(ProcgenCatalog catalog, MovementProfile player, MapSettings settings) {
            this.catalog = catalog;
            this.player = player;
            this.settings = settings;
            w = settings.width();
            h = settings.height();
            cell = catalog.cellSize();
            recipe = catalog.recipe(settings.preset());
            underground =
                settings.preset() == MapSettings.Preset.CAVE || settings.preset() == MapSettings.Preset.DUNGEON;
            var random = new SplittableRandom(settings.seed());
            double clearance = Math.max(player.halfExtent(true), player.halfExtent(false)) / cell;
            if (underground) { clearance += Math.max(0, Math.max(player.terrainScaleX(), player.terrainScaleY()) - 1); }
            if (clearance > Math.min(w, h) / 4.) {
                throw new IllegalArgumentException("Movement/terrain footprint is too large for this map");
            }
            topology = new Topology(settings, 1 + (int) Math.ceil(clearance), random.split());
            materials = random.split();
            lots = random.split();
            dressing = random.split();
            layers = new int[Layer.values().length][w * h];
            floor = layers[Layer.FLOOR.ordinal()];
            core = layers[Layer.WALL_CORE.ordinal()];
            edge = layers[Layer.WALL_EDGE.ordinal()];
            decor = layers[Layer.DECOR.ordinal()];
        }
        GeneratedMap run() {
            terrain();
            buildings();
            var geometry = collisionGrid();
            var planned = geometry.connect(topology.walk, topology.landmarks);
            dress(geometry, planned);
            // Rebuild from the exact final layer/placement payload, never a topology mask or a presumed-clear path.
            var proof = collisionGrid().connect(topology.walk, topology.landmarks);
            return new GeneratedMap(catalog, player, settings, layers, topology.landmarks, objects, proof.east(),
                                    proof.south());
        }
        private void terrain() {
            var path = new BitSet(w * h);
            var blocked = new BitSet(w * h);
            for (int i = 0; i < w * h; i++) {
                Tile tile = topology.landmarkFloor.get(i)
                    ? recipe.landmarks().pick(materials)
                    : recipe.pick(topology.walk.get(i) ? "ROUTE" : "GROUND", materials);
                floor[i] = tile.code();
                if (tile.role() == Role.ROUTE) { path.set(i); }
                if (underground && !topology.walk.get(i)) {
                    var wall = recipe.pick("SOLID_TERRAIN", materials);
                    // At non-unit terrain scale a fixture can protrude beyond the cell. Leave an exterior
                    // apron rather than clipping a fixture (which the normal runtime would NOT clip).
                    if (fitsCore(wall, i % w, i / w)) {
                        core[i] = wall.code();
                        blocked.set(i);
                        for (int j = 0; j < wall.fixtures().size(); j++) {
                            occupancy(GeneratedMap.terrainFixture(wall, i % w, i / w, j, cell, player), 0, true);
                        }
                    }
                }
            }
            for (int i = 0; i < w * h; i++) {
                if (path.get(i)) {
                    String mask = facing(path, w, h, i);
                    if (mask != null) {
                        var tile = recipe.pick("floor/" + mask, materials);
                        if (tile != null) { floor[i] = tile.code(); }
                    }
                }
                if (blocked.get(i)) {
                    String mask = facing(blocked, w, h, i);
                    if (mask != null) {
                        var wall = recipe.pick(catalog.tile(core[i]).set() + "/" + mask, materials);
                        if (wall != null) { edge[i] = wall.code(); }
                    }
                }
            }
        }
        private boolean fitsCore(Tile tile, int x, int y) {
            for (int j = 0; j < tile.fixtures().size(); j++) {
                if (!inside(GeneratedMap.terrainFixture(tile, x, y, j, cell, player))) { return false; }
            }
            return true;
        }
        private SweptRoutes collisionGrid() {
            var grid = new SweptRoutes(w, h, cell, player);
            for (int i = 0; i < core.length; i++) {
                var tile = catalog.tile(core[i]);
                if (tile != null) {
                    for (int j = 0; j < tile.fixtures().size(); j++) {
                        grid.add(GeneratedMap.terrainFixture(tile, i % w, i / w, j, cell, player));
                    }
                }
            }
            for (var p : objects) {
                for (int i = 0; i < p.tile().fixtures().size(); i++) { grid.add(p.fixture(i)); }
            }
            return grid;
        }
        private void buildings() {
            if (settings.preset() != MapSettings.Preset.CITY) { return; }
            for (var block : topology.blocks) {
                // Preserve the weighted first choice whenever possible. For a constrained lot try each
                // compatible native silhouette once, rather than hoping a low-weight small building is drawn.
                Tile first = recipe.pick("BUILDING", lots);
                if (!installExterior(first, block)) {
                    for (var alternative : recipe.buildings()) {
                        if (alternative != first && installExterior(alternative, block)) { break; }
                    }
                }
            }
            if (objects.isEmpty()) {
                throw new IllegalArgumentException("No native city exterior fits these blocks/player clearance");
            }
        }
        private boolean installExterior(Tile tile, Topology.Block block) {
            var p = exterior(tile, block);
            if (p == null || !reserve(p)) { return false; }
            objects.add(p);
            topology.landmarks.add(new Landmark("door", p.door()));
            return true;
        }
        private Placement exterior(Tile t, Topology.Block b) {
            int l = b.left() * cell, top = b.top() * cell, r = b.right() * cell, bottom = b.bottom() * cell;
            if (r - l < t.width() || bottom - top < t.height()) { return null; }
            String side = t.streetSide();
            boolean horizontal = side.equals("n") || side.equals("s");
            int from = horizontal ? l : top, to = horizontal ? r - t.width() : bottom - t.height();
            int lo = (int) Math.ceil((from + (double) t.doorOffsetPx()) / cell - .5);
            int hi = (int) Math.floor((to + (double) t.doorOffsetPx()) / cell - .5);
            if (lo > hi) { return null; }
            int along = lots.nextInt(lo, hi + 1);
            double anchor = (along + .5) * cell - t.doorOffsetPx();
            // Put the approach directly outside the authored image side, aligned exactly with doorOffsetPx.
            double gap = Math.max(0, player.halfExtent(!horizontal) - cell * .5 + 1);
            if (gap + (horizontal ? t.height() : t.width()) > (horizontal ? bottom - top : r - l)) { return null; }
            return switch (side) {
                case "s" -> new Placement(t, anchor, bottom - gap, new Cell(along, b.bottom()));
                case "n" -> new Placement(t, anchor, top + gap + t.height(), new Cell(along, b.top() - 1));
                case "e" -> new Placement(t, r - gap - t.width(), anchor + t.height(), new Cell(b.right(), along));
                case "w" -> new Placement(t, l + gap, anchor + t.height(), new Cell(b.left() - 1, along));
                default -> throw new AssertionError(side);
            };
        }
        private void dress(SweptRoutes grid, SweptRoutes.Certificate protectedRoute) {
            int attempts = w * h * settings.decoration() / 600;
            for (int n = 0; n < attempts; n++) {
                int i = dressing.nextInt(w * h), x = i % w, y = i / w;
                boolean walk = topology.walk.get(i);
                // Underground props belong to the excavated area. Outside, preserve trails, clearings and streets.
                if (underground != walk) { continue; }
                var t = recipe.pick("dressing", dressing);
                if (t == null) { return; }
                boolean detail = t.role() == Role.DECOR;
                double left = x * cell, bottom = (y + 1) * cell;
                if (!detail) {
                    left += dressing.nextInt(cell);
                    bottom -= dressing.nextInt(cell);
                }
                var p = new Placement(t, left, bottom, null);
                var image = image(p);
                if (!inside(image) || !onSurface(image, underground) || (detail && decor[i] != 0)) { continue; }
                boolean cuts = false;
                for (int j = 0; j < t.fixtures().size(); j++) { cuts |= grid.cuts(p.fixture(j), protectedRoute); }
                if (!cuts && reserve(p)) {
                    if (detail) {
                        decor[i] = t.code();
                    } else {
                        objects.add(p);
                    }
                }
            }
        }
        private boolean onSurface(Rect rect, boolean open) {
            int l = (int) Math.floor(rect.x() / cell), r = (int) Math.ceil(rect.right() / cell);
            for (int y = (int) Math.floor(rect.y() / cell); y < (int) Math.ceil(rect.bottom() / cell); y++) {
                int start = y * w + l;
                int opposite = open ? topology.walk.nextClearBit(start) : topology.walk.nextSetBit(start);
                if (opposite >= 0 && opposite < y * w + r) { return false; }
            }
            return true;
        }
        private boolean reserve(Placement p) {
            var t = p.tile();
            // Spacing/reservation is a dressing decision only. It must not create any fixture.
            List<Rect> footprints;
            if (t.reserveImage()) {
                footprints = List.of(image(p));
            } else if (t.fixtures().isEmpty()) {
                footprints = List.of(new Rect(p.x(), p.bottom() - 1, 1, 1));
            } else {
                footprints = new ArrayList<>();
                for (int j = 0; j < t.fixtures().size(); j++) { footprints.add(p.fixture(j)); }
            }
            for (var rect : footprints) {
                if (!occupancy(rect, t.spacingPx(), false)) { return false; }
            }
            for (var rect : footprints) { occupancy(rect, t.spacingPx(), true); }
            return true;
        }
        private boolean occupancy(Rect rect, int space, boolean write) {
            int l = Math.max(0, (int) Math.floor((rect.x() - space) / cell));
            int r = Math.min(w, (int) Math.ceil((rect.right() + space) / cell));
            int t = Math.max(0, (int) Math.floor((rect.y() - space) / cell));
            int b = Math.min(h, (int) Math.ceil((rect.bottom() + space) / cell));
            for (int y = t; y < b; y++) {
                if (write) {
                    occupied.set(y * w + l, y * w + r);
                } else {
                    int i = occupied.nextSetBit(y * w + l);
                    if (i >= 0 && i < y * w + r) { return false; }
                }
            }
            return true;
        }
        private static Rect image(Placement p) {
            return new Rect(p.x(), p.bottom() - p.tile().height(), p.tile().width(), p.tile().height());
        }
        private boolean inside(Rect r) {
            return r.x() >= 0 && r.y() >= 0 && r.right() <= w * cell && r.bottom() <= h * cell;
        }
    }

    /** Run on the material's OWN side of the interface. Directions name the facing background, not the material. */
    static String facing(BitSet mask, int w, int h, int i) {
        int x = i % w, y = i / w;
        boolean n = y > 0 && !mask.get(i - w), s = y + 1 < h && !mask.get(i + w);
        boolean west = x > 0 && !mask.get(i - 1), e = x + 1 < w && !mask.get(i + 1);
        if (n) { return west ? "nw" : e ? "ne" : "n"; }
        if (s) { return west ? "sw" : e ? "se" : "s"; }
        if (west) { return "w"; }
        if (e) { return "e"; }
        if (y > 0 && x > 0 && !mask.get(i - w - 1)) { return "inner-nw"; }
        if (y > 0 && x + 1 < w && !mask.get(i - w + 1)) { return "inner-ne"; }
        if (y + 1 < h && x > 0 && !mask.get(i + w - 1)) { return "inner-sw"; }
        if (y + 1 < h && x + 1 < w && !mask.get(i + w + 1)) { return "inner-se"; }
        return null;
    }
}
