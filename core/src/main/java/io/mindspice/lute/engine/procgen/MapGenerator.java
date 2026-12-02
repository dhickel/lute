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
        SweptRoutes geometry;
        SweptRoutes.Certificate protectedRoute;

        Build(ProcgenCatalog catalog, MovementProfile player, MapSettings settings) {
            this.catalog = catalog;
            this.player = player;
            recipe = catalog.recipe(settings);
            this.settings = settings.withBiome(recipe.id());
            w = settings.width();
            h = settings.height();
            cell = catalog.cellSize();
            underground = settings.preset() == MapSettings.Preset.CAVE || settings.preset() == MapSettings.Preset.DUNGEON;
            var random = new SplittableRandom(settings.seed());
            double clearance = Math.max(player.halfExtent(true), player.halfExtent(false)) / cell;
            if (underground || recipe.form().equals("quay")) {
                clearance += Math.max(0, Math.max(player.terrainScaleX(), player.terrainScaleY()) - 1);
            }
            if (clearance > Math.min(w, h) / 4.) {
                throw new IllegalArgumentException("Movement/terrain footprint is too large for this map");
            }
            topology = new Topology(settings, 1 + (int)Math.ceil(clearance), recipe.form(), random.split());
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
            if (settings.preset() == MapSettings.Preset.CITY) { buildings(); }
            terrain();
            geometry = collisionGrid();
            protectedRoute = geometry.connect(topology.walk, topology.landmarks);
            if (settings.decoration() > 0) {
                if (recipe.form().equals("legacy") || underground) { scatter(); }
                else if (settings.preset() == MapSettings.Preset.CITY) { furnishTown(); }
                else { plantWoodland(); }
            }
            // Rebuild from the exact final fixtures, never from a presumed-clear semantic mask.
            var proof = collisionGrid().connect(topology.walk, topology.landmarks);
            return new GeneratedMap(catalog, player, settings, layers, topology.landmarks, objects, proof.east(), proof.south());
        }
        private void terrain() {
            var path = new BitSet(w * h);
            var blocked = new BitSet(w * h);
            for (int i = 0; i < w * h; i++) {
                Tile tile = topology.deck.get(i) ? recipe.pick("DECK", materials)
                    : topology.landmarkFloor.get(i) ? recipe.landmarks().pick(materials)
                    : recipe.pick(topology.walk.get(i) ? "ROUTE" : "GROUND", materials);
                floor[i] = tile.code();
                if (tile.role() == Role.ROUTE || tile.role() == Role.COURT) { path.set(i); }
                if (underground && !topology.walk.get(i) || topology.water.get(i)) {
                    var wall = recipe.pick("SOLID_TERRAIN", materials);
                    if (fitsCore(wall, i % w, i / w)) {
                        core[i] = wall.code();
                        blocked.set(i);
                    }
                }
            }
            for (int i = 0; i < w * h; i++) {
                if (path.get(i) && !topology.stoops.get(i)) {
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
            // Use the actual street banks, not the bounding box of a parcel. Shuffle once so
            // greedy fitting doesn't favor a particular side or corner of the map.
            int[] banks = new int[w * h];
            int count = 0;
            for (int i = topology.walk.nextSetBit(0); i >= 0; i = topology.walk.nextSetBit(i + 1)) {
                if (!topology.walk.get(i - w) || !topology.walk.get(i + w) ||
                    !topology.walk.get(i - 1) || !topology.walk.get(i + 1)) { banks[count++] = i; }
            }
            for (int j = count; j > 0; j--) {
                int n = lots.nextInt(j), i = banks[n];
                banks[n] = banks[j - 1];
                if (topology.deck.get(i) || !objects.isEmpty() && topology.district[i] < 0 && lots.nextInt(7) != 0) { continue; }
                var t = recipe.pick("BUILDING", lots);
                if (!lot(t, i) && objects.isEmpty()) {
                    for (var alternative : recipe.buildings()) { if (alternative != t && lot(alternative, i)) { break; } }
                }
            }
            if (objects.isEmpty()) { throw new IllegalArgumentException("No native building front fits these streets/player clearance"); }
        }
        private boolean lot(Tile t, int bank) {
            String side = t.streetSide();
            int dx = side.equals("w") ? 1 : side.equals("e") ? -1 : 0;
            int dy = side.equals("n") ? 1 : side.equals("s") ? -1 : 0;
            if (topology.walk.get(bank + dx + dy * w)) { return false; }
            int bx = bank % w, by = bank / w;
            int gap = (int)Math.ceil(Math.max(0, player.halfExtent(dx != 0) + 1 - cell * .5));
            int setback = lots.nextInt(4);
            for (int step = setback; step <= setback + 2; step++) {
                int x = bx + step * dx, y = by + step * dy;
                if (x < topology.margin / 2 || y < topology.margin / 2 || x >= w - topology.margin / 2 || y >= h - topology.margin / 2) { break; }
                double left = dx == 0 ? (x + .5) * cell - t.doorOffsetPx() : dx < 0 ? x * cell - t.width() - gap : (x + 1) * cell + gap;
                double bottom = dy == 0 ? (y + .5) * cell - t.doorOffsetPx() + t.height() : dy < 0 ? y * cell - gap : (y + 1) * cell + t.height() + gap;
                var p = new Placement(t, left, bottom, new Cell(x, y));
                var image = image(p);
                if (!inside(image) || !surface(image, topology.walk, false) || !surface(image, topology.water, false)) { continue; }
                // A short stoop joins a set-back door to the sampled bank. Never put one through an earlier building.
                var apron = new Rect(Math.min(x, bx) * cell, Math.min(y, by) * cell,
                                     (Math.abs(x - bx) + 1) * cell, (Math.abs(y - by) + 1) * cell);
                if (!surface(apron, topology.water, false) || !occupancy(apron, 0, false) || !reserve(p)) { continue; }
                int l = Math.min(x, bx), r = Math.max(x, bx), top = Math.min(y, by), b = Math.max(y, by);
                topology.box(topology.walk, l, top, r, b);
                topology.box(topology.stoops, l, top, r, b);
                for (int row = top; row <= b; row++) { topology.landmarkFloor.clear(row * w + l, row * w + r + 1); }
                // Protect the player's swept volume on the stoop from later foundations.
                occupancy(apron, gap, true);
                objects.add(p);
                topology.landmarks.add(new Landmark("door", p.door()));
                return true;
            }
            return false;
        }
        private void scatter() {
            int attempts = w * h * settings.decoration() / 600;
            for (int n = 0; n < attempts; n++) {
                int i = dressing.nextInt(w * h);
                if (underground != topology.walk.get(i)) { continue; }
                place(recipe.pick("dressing", dressing), i % w, i / w, underground ? Site.OPEN : Site.LAND);
            }
        }
        private void plantWoodland() {
            int density = settings.decoration();
            if (recipe.form().equals("camp")) { makeCamps(); }
            // Trunks may interleave; crown footprints are neither fixtures nor rectangular exclusion zones.
            int attempts = w * h * density / 120;
            for (int n = 0; n < attempts; n++) {
                int i = dressing.nextInt(w * h), shade = topology.cover[i];
                if (topology.walk.get(i) || dressing.nextInt(10000) >= shade * shade) { continue; }
                place(recipe.pick("canopy", dressing), i % w, i / w, Site.CANOPY);
            }
            // Colonies share a species and a center. Ferns at the wood edge, flower drifts in the light;
            // outcrops are fewer and wider apart. Keep the middle of the ride readable.
            for (int n = 0; n < w * h * density / 1400; n++) {
                int i = dressing.nextInt(w * h), roll = dressing.nextInt(100);
                String use = roll < 14 ? "rock" : topology.cover[i] > 38 || roll < 48 ? "understory" : "accent";
                var species = recipe.pick(use, dressing);
                int count = use.equals("rock") ? 1 + dressing.nextInt(3) : 3 + dressing.nextInt(7);
                int radius = use.equals("rock") ? 4 : 3;
                for (int j = 0; j < count; j++) {
                    int x = i % w + dressing.nextInt(-radius, radius + 1), y = i / w + dressing.nextInt(-radius, radius + 1);
                    place(species, x, y, Site.VERGE);
                }
            }
        }
        private void makeCamps() {
            for (var mark : topology.landmarks) {
                if (!mark.kind().equals("glade")) { continue; }
                var c = mark.cell();
                if (dressing.nextInt(3) == 0) {
                    for (int j = 0; j < 8; j++) {
                        place(recipe.pick("grave", dressing), c.x() + (j % 4 - 2) * 3, c.y() + (j / 4) * 3 + 2, Site.PLAZA);
                    }
                } else {
                    place(recipe.pick("hearth", dressing), c.x() + 1, c.y() + 1, Site.PLAZA);
                    for (int dx : new int[]{-4, 4}) {
                        var tent = recipe.pick("camp", dressing);
                        if (!place(tent, c.x() + dx, c.y() - 2, Site.PLAZA)) { place(tent, c.x() + dx, c.y() + 3, Site.PLAZA); }
                        place(recipe.pick("bedroll", dressing), c.x() + dx, c.y(), Site.PLAZA);
                    }
                }
            }
        }
        private void furnishTown() {
            String[] districtUses = {"wares", "work", "garden", "civic"};
            int fronts = objects.size(), density = settings.decoration();
            for (int i = 0; i < fronts; i++) {
                var front = objects.get(i);
                Cell c = front.door();
                int district = topology.district[c.x() + w * c.y()];
                String trade = district < 0 ? "garden" : districtUses[district];
                int sign = dressing.nextBoolean() ? 1 : -1;
                boolean horizontal = front.tile().streetSide().equals("s") || front.tile().streetSide().equals("n");
                // Paired shopfronts/gardens form small scenes, never a loose field of random carts.
                for (int j = 0; j < 2 + density / 24; j++) {
                    if (dressing.nextInt(110) >= density + 10) { continue; }
                    int along = sign * (2 + j % 3 * 2), out = 1 + j / 3 * 2;
                    if (front.tile().streetSide().equals("n") || front.tile().streetSide().equals("w")) { out = -out; }
                    String use = j == 1 && i % 3 == 0 ? "lamp" : j == 3 ? "accent" : trade;
                    place(recipe.pick(use, dressing), c.x() + (horizontal ? along : out),
                          c.y() + (horizontal ? out : along), Site.PLAZA);
                }
            }
            for (var c : topology.courts) {
                // Front doorways remain clear; mark court entrances with opposing lamps and a civic focus.
                var lamp = recipe.pick("lamp", dressing);
                for (int dx : new int[]{-4, 4}) {
                    for (int dy : new int[]{-3, 3}) { place(lamp, c.x() + dx, c.y() + dy, Site.PLAZA); }
                }
                if (density >= 15) { place(recipe.pick("civic", dressing), c.x() + 2, c.y() - 1, Site.PLAZA); }
            }
            for (var landmark : topology.landmarks) {
                if (!landmark.kind().equals("pier")) { continue; }
                var c = landmark.cell();
                if (dressing.nextInt(3) != 0 || !place(recipe.pick("berth", dressing), c.x() + topology.pad + 1, c.y(), Site.BERTH)) {
                    var dock = recipe.pick("dock", dressing);
                    if (!place(dock, c.x(), c.y(), Site.OPEN)) { place(dock, c.x(), c.y() - 2, Site.OPEN); }
                }
                var coping = recipe.pick("quay-wall", dressing);
                if (coping != null) {
                    int bank = c.y();
                    while (bank > 1 && topology.water.get(bank * w + c.x() + topology.pad + 2)) { bank--; }
                    place(coping, c.x() + topology.pad + 4, bank - 1, Site.PLAZA);
                }
                var boat = recipe.pick("ship", dressing);
                if (boat != null) {
                    int berth = topology.pad + 2 + (boat.width() + 2 * cell - 1) / (2 * cell);
                    for (int side : new int[]{1, -1}) {
                        if (place(boat, c.x() + side * berth, c.y() + boat.height() / cell, Site.WATER)) { break; }
                    }
                }
            }
            // Parks and cottage orchards are clumps with open space between them.
            for (int n = 0; n < w * h * density / 6500; n++) {
                int x = dressing.nextInt(w), y = dressing.nextInt(h);
                var planting = recipe.pick(dressing.nextBoolean() ? "canopy" : "garden", dressing);
                for (int j = 0; j < 5; j++) { place(planting, x + dressing.nextInt(-4, 5), y + dressing.nextInt(-4, 5), Site.LAND); }
            }
        }
        private enum Site { LAND, OPEN, VERGE, CANOPY, PLAZA, WATER, BERTH }
        private boolean place(Tile t, int x, int y, Site site) {
            if (t == null || x < 0 || y < 0 || x >= w || y >= h) { return false; }
            boolean detail = t.role() == Role.DECOR;
            int col = x - (t.width() / cell) / 2, row = y;
            double left = detail ? col * cell : (x + .5) * cell - t.width() / 2. + dressing.nextInt(cell) - cell / 2;
            double bottom = (y + 1) * cell - (detail ? 0 : dressing.nextInt(cell));
            if (site == Site.BERTH) {
                // The hull fixture places the water half of this assembled slip; its planked half overlaps the pier.
                left = x * cell - (int)(t.fixtures().getFirst().x() / cell) * cell;
                bottom = (y + 1) * cell;
            }
            var p = new Placement(t, Math.floor(left), bottom, null);
            var image = image(p);
            if (!inside(image) || detail && decor[col + row * w] != 0) { return false; }
            if (site == Site.BERTH) {
                if (!surface(p.fixture(0), topology.water, true) || !topology.deck.get(y * w + x - 1)) { return false; }
            } else if (!surface(image, topology.water, site == Site.WATER)) { return false; }
            if (site == Site.CANOPY) {
                // Permit a fringe over the clearing; do not hide trails under a tunnel of crowns.
                var middle = new Rect(p.x() + t.width() / 4., image.y() + t.height() / 4., t.width() * .5, t.height() * .75);
                if (!surface(middle, topology.walk, false)) { return false; }
            } else if (site == Site.VERGE) {
                if (topology.walk.get(y * w + x) && !topology.landmarkFloor.get(y * w + x)) { return false; }
            } else if (site == Site.OPEN || site == Site.LAND) {
                if (!surface(image, topology.walk, site == Site.OPEN)) { return false; }
            }
            for (int j = 0; j < t.fixtures().size(); j++) {
                if (geometry.cuts(p.fixture(j), protectedRoute)) { return false; }
            }
            if (!reserve(p)) { return false; }
            if (detail) { decor[col + row * w] = t.code(); } else { objects.add(p); }
            return true;
        }
        private boolean surface(Fixture shape, BitSet mask, boolean set) {
            int l = (int)Math.floor(shape.x() / cell), r = (int)Math.ceil(shape.right() / cell);
            for (int y = (int)Math.floor(shape.y() / cell); y < (int)Math.ceil(shape.bottom() / cell); y++) {
                int start = y * w + l;
                int opposite = set ? mask.nextClearBit(start) : mask.nextSetBit(start);
                while (opposite >= 0 && opposite < y * w + r) {
                    int x = opposite % w;
                    if (!(shape instanceof Ellipse ellipse) || ellipse.touchesBox(x * cell, y * cell, (x + 1) * cell, (y + 1) * cell)) {
                        return false;
                    }
                    opposite = set ? mask.nextClearBit(opposite + 1) : mask.nextSetBit(opposite + 1);
                }
            }
            return true;
        }
        private boolean reserve(Placement p) {
            var t = p.tile();
            List<Fixture> footprints;
            if (t.reserveImage()) { footprints = List.of(image(p)); }
            else if (t.fixtures().isEmpty()) { footprints = List.of(new Rect(p.x(), p.bottom() - 1, 1, 1)); }
            else {
                footprints = new ArrayList<>();
                for (int j = 0; j < t.fixtures().size(); j++) { footprints.add(p.fixture(j)); }
            }
            for (var shape : footprints) { if (!occupancy(shape, t.spacingPx(), false)) { return false; } }
            for (var shape : footprints) { occupancy(shape, t.spacingPx(), true); }
            return true;
        }
        private boolean occupancy(Fixture shape, double space, boolean write) {
            int l = Math.max(0, (int)Math.floor((shape.x() - space) / cell));
            int r = Math.min(w, (int)Math.ceil((shape.right() + space) / cell));
            int t = Math.max(0, (int)Math.floor((shape.y() - space) / cell));
            int b = Math.min(h, (int)Math.ceil((shape.bottom() + space) / cell));
            for (int y = t; y < b; y++) {
                if (shape instanceof Ellipse ellipse) {
                    for (int x = l; x < r; x++) {
                        if (!ellipse.touchesBox(x * cell - space, y * cell - space,
                                                (x + 1) * cell + space, (y + 1) * cell + space)) { continue; }
                        int i = y * w + x;
                        if (write) { occupied.set(i); }
                        else if (occupied.get(i)) { return false; }
                    }
                } else if (write) {
                    occupied.set(y * w + l, y * w + r);
                } else {
                    int i = occupied.nextSetBit(y * w + l);
                    if (i >= 0 && i < y * w + r) { return false; }
                }
            }
            return true;
        }
        private static Rect image(Placement p) { return new Rect(p.x(), p.bottom() - p.tile().height(), p.tile().width(), p.tile().height()); }
        private boolean inside(Fixture r) { return r.x() >= 0 && r.y() >= 0 && r.right() <= w * cell && r.bottom() <= h * cell; }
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
