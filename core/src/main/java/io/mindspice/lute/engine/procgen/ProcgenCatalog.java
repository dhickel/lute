package io.mindspice.lute.engine.procgen;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

/** Authenticated immutable revision. Paths and image crop coordinates are relative to the revision and top-left. */
public final class ProcgenCatalog {
    public enum Role { GROUND, ROUTE, TRANSITION, SOLID_TERRAIN, SOLID_PROP, BUILDING, DECOR }
    public record Rect(double x, double y, double width, double height) {
        public double right() { return x + width; }
        public double bottom() { return y + height; }
    }
    /** gidSpan reserves a complete grid sheet or the sparse collection range, not just the approved count. */
    public record Tileset(String name, boolean terrain, int gidSpan) {
        public String tsx() { return name + ".tsx"; }
    }
    public record Tile(int code, String set, String name, int localId, Role role, String edge, int weight, String image,
                       int sourceX, int sourceY, int width, int height, String atlasKey, boolean reserveImage,
                       int spacingPx, String streetSide, int doorOffsetPx, List<Rect> fixtures) {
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

    record Recipe(Map<String, Weighted<Weighted<Tile>>> groups, Weighted<Tile> landmarks, List<Tile> buildings) {
        Tile pick(String group, SplittableRandom r) {
            var choice = groups.get(group);
            return choice == null ? null : choice.pick(r).pick(r);
        }
    }
    private final Path directory;
    private final int cellSize;
    private final List<Tile> tiles;
    private final List<Tileset> sets;
    private final Map<MapSettings.Preset, Recipe> recipes;

    ProcgenCatalog(Path directory, int cellSize, List<Tile> tiles, List<Tileset> sets,
                   Map<MapSettings.Preset, Recipe> recipes) {
        this.directory = directory;
        this.cellSize = cellSize;
        this.tiles = List.copyOf(tiles);
        this.sets = List.copyOf(sets);
        this.recipes = Map.copyOf(recipes);
    }
    public static ProcgenCatalog load(Path catalogJson) throws IOException { return CatalogLoader.load(catalogJson); }
    public Path directory() { return directory; }
    public String revision() { return directory.getFileName().toString(); }
    public int cellSize() { return cellSize; }
    public List<Tile> tiles() { return tiles; }
    public List<Tileset> sets() { return sets; }
    Tile tile(int code) { return code == 0 ? null : tiles.get(code - 1); }
    Recipe recipe(MapSettings.Preset preset) {
        var recipe = recipes.get(preset);
        if (recipe == null) {
            throw new IllegalArgumentException("Revision " + revision() + " has no " + preset + " recipe");
        }
        return recipe;
    }
}
