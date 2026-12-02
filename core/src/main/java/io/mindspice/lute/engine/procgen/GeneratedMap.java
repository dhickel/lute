package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.ProcgenCatalog.*;

import java.util.BitSet;
import java.util.List;

/** One validated snapshot. Cell rows, fixture bounds, and native object anchors all use Tiled's Y-down pixels. */
public final class GeneratedMap {
    /** Tile layers precede depth-sorted Objects so understory and street clutter stay below roofs/crowns. */
    public enum Layer { FLOOR, WALL_CORE, WALL_EDGE, DECOR }
    public record Cell(int x, int y) {}
    public record Landmark(String kind, Cell cell) {}
    /** x/bottom is Tiled's bottom-left anchor. Only buildings have a non-null door approach. */
    public record Placement(Tile tile, double x, double bottom, Cell door) {
        public Fixture fixture(int index) {
            return atAnchor(tile.fixtures().get(index), x, bottom, tile.height(), 1, 1);
        }
    }
    private final ProcgenCatalog catalog;
    private final MovementProfile movement;
    private final MapSettings settings;
    private final int[][] layers;
    private final List<Landmark> landmarks;
    private final List<Placement> objects;
    private final BitSet east, south;

    // Builder transfers exclusive ownership of the primitive grids and certificate at publication.
    GeneratedMap(ProcgenCatalog catalog, MovementProfile movement, MapSettings settings, int[][] layers,
                 List<Landmark> landmarks, List<Placement> objects, BitSet east, BitSet south) {
        this.catalog = catalog;
        this.movement = movement;
        this.settings = settings;
        this.layers = layers;
        this.landmarks = List.copyOf(landmarks);
        this.objects = List.copyOf(objects);
        this.east = east;
        this.south = south;
    }
    public ProcgenCatalog catalog() { return catalog; }
    public MovementProfile movement() { return movement; }
    public MapSettings settings() { return settings; }
    public List<Placement> objects() { return objects; }
    public List<Landmark> landmarks() { return landmarks; }
    public Tile tile(Layer layer, int x, int y) { return catalog.tile(layers[layer.ordinal()][index(x, y)]); }
    /** A certificate edge runs between neighboring cell centers. All door approaches and landmarks are on it. */
    public boolean routeEast(int x, int y) { return east.get(index(x, y)); }
    public boolean routeSouth(int x, int y) { return south.get(index(x, y)); }
    private int index(int x, int y) {
        return java.util.Objects.checkIndex(x, settings.width())
            + settings.width() * java.util.Objects.checkIndex(y, settings.height());
    }
    public Fixture terrainFixture(int x, int y, int index) {
        return terrainFixture(tile(Layer.WALL_CORE, x, y), x, y, index, catalog.cellSize(), movement);
    }
    static Fixture terrainFixture(Tile tile, int x, int y, int index, int cell, MovementProfile movement) {
        return atAnchor(tile.fixtures().get(index), x * cell, (y + 1) * cell, cell,
                        movement.terrainScaleX(), movement.terrainScaleY());
    }
    private static Fixture atAnchor(Fixture f, double left, double bottom, int imageHeight, double sx, double sy) {
        double x = left + f.x() * sx, y = bottom - (imageHeight - f.y()) * sy;
        double w = f.width() * sx, h = f.height() * sy;
        return switch (f) {
            case Rect ignored -> new Rect(x, y, w, h);
            case Ellipse ignored -> new Ellipse(x, y, w, h);
        };
    }
}
