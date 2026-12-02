package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.ProcgenCatalog.*;

import java.util.BitSet;
import java.util.List;

/** One validated snapshot. Cell rows, fixture bounds, and native object anchors all use Tiled's Y-down pixels. */
public final class GeneratedMap {
    /** FLOOR, WALL_CORE and WALL_EDGE precede visible Objects; DECOR is a foreground tile layer. */
    public enum Layer { FLOOR, WALL_CORE, WALL_EDGE, DECOR }
    public record Cell(int x, int y) {}
    public record Landmark(String kind, Cell cell) {}
    /** x/bottom is Tiled's bottom-left anchor. Only buildings have a non-null door approach. */
    public record Placement(Tile tile, double x, double bottom, Cell door) {
        public Rect fixture(int index) {
            var r = tile.fixtures().get(index);
            return new Rect(x + r.x(), bottom - tile.height() + r.y(), r.width(), r.height());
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
    public Rect terrainFixture(int x, int y, int index) {
        return terrainFixture(tile(Layer.WALL_CORE, x, y), x, y, index, catalog.cellSize(), movement);
    }
    static Rect terrainFixture(Tile tile, int x, int y, int index, int cell, MovementProfile movement) {
        var r = tile.fixtures().get(index);
        return new Rect(x * cell + r.x() * movement.terrainScaleX(),
                        (y + 1) * cell - (cell - r.y()) * movement.terrainScaleY(),
                        r.width() * movement.terrainScaleX(), r.height() * movement.terrainScaleY());
    }
}
