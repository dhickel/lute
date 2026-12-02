package io.mindspice.lute.engine.procgen;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

/** Authenticated immutable revision. Paths and image crop coordinates are relative to the revision and top-left. */
public final class ProcgenCatalog {
    public enum Role { GROUND, ROUTE, COURT, DECK, TRANSITION, SOLID_TERRAIN, SOLID_PROP, BUILDING, DECOR }
    /** Native, unrotated Tiled geometry in Y-down pixels. Ellipse coordinates bound the oval, not a solid box. */
    public sealed interface Fixture permits Rect, Ellipse {
        double x();
        double y();
        double width();
        double height();
        default double right() { return x() + width(); }
        default double bottom() { return y() + height(); }
    }
    public record Rect(double x, double y, double width, double height) implements Fixture {}
    public record Ellipse(double x, double y, double width, double height) implements Fixture {
        // In unit-circle coordinates the point of the box nearest the origin decides intersection.
        boolean touchesBox(double left, double top, double right, double bottom) {
            double rx = width * .5, ry = height * .5;
            double cx = x + rx, cy = y + ry;
            double dx = Math.max(0, Math.max(left - cx, cx - right)) / rx;
            double dy = Math.max(0, Math.max(top - cy, cy - bottom)) / ry;
            return dx * dx + dy * dy <= 1;
        }
    }
    /** gidSpan reserves a complete grid sheet or the sparse collection range, not just the approved count. */
    public record Tileset(String name, boolean terrain, int gidSpan) {
        public String tsx() { return name + ".tsx"; }
    }
    public record Tile(int code, String set, String name, int localId, Role role, String edge, int weight, String image,
                       int sourceX, int sourceY, int width, int height, String atlasKey, boolean reserveImage,
                       int spacingPx, String streetSide, int doorOffsetPx, List<Fixture> fixtures, String use) {
        public Tile { fixtures = List.copyOf(fixtures); }
        public String qualifiedId() { return set + ":" + name; }
    }

    // Choices are compiled in lexical qualified-ID order. First select the set using its recipe weight,
    // then a member using its local weight: adding a variant must not make the whole set more probable.
    static final class Weighted<T> {
        private final List<T> choices;
        private final long[] ends;
        Weighted(List<T> choices, List<Integer> weights) {
            this.choices = List.copyOf(choices);
            ends = new long[weights.size()];
            long sum = 0;
            for (int i = 0; i < ends.length; i++) { ends[i] = sum += weights.get(i); }
        }
        T pick(SplittableRandom random) {
            if (ends.length == 1) { return choices.getFirst(); }
            long n = random.nextLong(ends[ends.length - 1]) + 1;
            int i = java.util.Arrays.binarySearch(ends, n);
            return choices.get(i < 0 ? ~i : i);
        }
    }

    record Recipe(String id, MapSettings.Preset family, String form, Map<String, Weighted<Weighted<Tile>>> groups,
                  Weighted<Tile> landmarks, List<Tile> buildings, List<Tile> palette) {
        Tile pick(String group, SplittableRandom r) {
            var choice = groups.get(group);
            return choice == null ? null : choice.pick(r).pick(r);
        }
    }
    private final Path directory;
    private final int cellSize;
    private final List<Tile> tiles;
    private final List<Tileset> sets;
    private final Map<String, Recipe> recipes;
    private final Map<MapSettings.Preset, String> primary;

    ProcgenCatalog(Path directory, int cellSize, List<Tile> tiles, List<Tileset> sets,
                   Map<String, Recipe> recipes, Map<MapSettings.Preset, String> primary) {
        this.directory = directory;
        this.cellSize = cellSize;
        this.tiles = List.copyOf(tiles);
        this.sets = List.copyOf(sets);
        this.recipes = Map.copyOf(recipes);
        this.primary = Map.copyOf(primary);
    }
    public static ProcgenCatalog load(Path catalogJson) throws IOException { return CatalogLoader.load(catalogJson); }
    public Path directory() { return directory; }
    public String revision() { return directory.getFileName().toString(); }
    public int cellSize() { return cellSize; }
    public List<Tile> tiles() { return tiles; }
    public List<Tileset> sets() { return sets; }
    Tile tile(int code) { return code == 0 ? null : tiles.get(code - 1); }
    /** Primary kit first, then stable alphabetical choices. */
    public List<String> biomes(MapSettings.Preset family) {
        return recipes.values().stream().filter(r -> r.family == family).map(Recipe::id)
            .sorted(java.util.Comparator.<String, Boolean>comparing(id -> !id.equals(primary.get(family)))
                .thenComparing(java.util.Comparator.naturalOrder())).toList();
    }
    public List<Tile> palette(MapSettings settings) { return recipe(settings).palette; }
    Recipe recipe(MapSettings settings) {
        String id = settings.biome() == null ? primary.get(settings.preset()) : settings.biome();
        var recipe = id == null ? null : recipes.get(id);
        if (recipe == null || recipe.family != settings.preset()) {
            throw new IllegalArgumentException("Revision " + revision() + " has no " + settings.preset() + " recipe: " + id);
        }
        return recipe;
    }
}
