package io.mindspice.lute.engine.procgen;

import java.util.Objects;

/** Both controls are inclusive integer percentages. The layout control is specific to the preset. */
public record MapSettings(Preset preset, long seed, int width, int height, int decoration, int layout, String biome) {
    /** A request without a specific kit uses the catalog's authored primary biome for this family. */
    public MapSettings(Preset preset, long seed, int width, int height, int decoration, int layout) {
        this(preset, seed, width, height, decoration, layout, null);
    }
    public MapSettings withBiome(String id) { return new MapSettings(preset, seed, width, height, decoration, layout, id); }
    public enum Preset { FOREST, CITY, CAVE, DUNGEON }

    public MapSettings {
        Objects.requireNonNull(preset, "preset");
        if (width < 64 || width > 512 || height < 64 || height > 512) {
            throw new IllegalArgumentException("width and height must independently be in [64,512]");
        }
        if (decoration < 0 || decoration > 100 || layout < 0 || layout > 100) {
            throw new IllegalArgumentException("decoration and layout must be in [0,100]");
        }
    }
}
