package io.mindspice.lute.procgenlab;

import io.mindspice.lute.engine.procgen.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.*;

/** The UI submits immutable requests. Workers return CPU data only; neither worker owns the displayed map. */
final class LabSession implements AutoCloseable {
    record Draft(MapSettings.Preset preset, String seed, String width, String height, String decoration, String layout, String biome) {
        MapSettings settings() {
            try {
                return new MapSettings(preset, Long.parseLong(seed.trim()), Integer.parseInt(width.trim()),
                    Integer.parseInt(height.trim()), Integer.parseInt(decoration.trim()), Integer.parseInt(layout.trim()), biome);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Enter whole numbers; seed must fit a signed 64-bit integer.");
            }
        }
    }
    record Ready(Preview preview, String error, long generationMs, long prepareMs) {}
    record Exported(Path path, String error) {}
    private final Path raw, catalogFile;
    private final ThreadPoolExecutor generation = worker("lab-generation");
    private final ThreadPoolExecutor exports = worker("lab-export");
    private volatile long latest;
    private Ready ready;
    private Exported exported;
    private boolean exporting;
    // Confined to the generation worker, loaded on first use.
    private ProcgenCatalog catalog;
    private MovementProfile player;
    private CatalogArt art;
    private String artBiome;

    LabSession(Path raw, Path catalogFile) {
        this.raw = raw.toAbsolutePath().normalize();
        this.catalogFile = catalogFile;
    }
    private static ThreadPoolExecutor worker(String name) {
        return new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1), Thread.ofPlatform().name(name).factory());
    }
    synchronized void regenerate(Draft draft) {
        long id = ++latest;
        generation.getQueue().clear();
        ready = null;
        var settings = draft.settings(); // A rejected submission also invalidates any older completion.
        generation.execute(() -> generate(id, settings));
    }
    private void generate(long id, MapSettings settings) {
        Ready result;
        try {
            if (catalog == null) {
                catalog = ProcgenCatalog.load(catalogFile == null ? findCatalog(raw) : catalogFile);
            }
            if (player == null) { player = MovementProfile.load(raw.resolve("data/player.json"), raw.resolve("game.settings.json")); }
            if (id != latest) { return; }
            long start = System.nanoTime();
            var map = MapGenerator.generate(catalog, player, settings);
            long generated = System.nanoTime();
            if (id != latest) { return; }
            if (!map.settings().biome().equals(artBiome)) {
                art = new CatalogArt(catalog, map.settings());
                artBiome = map.settings().biome();
            }
            var preview = new Preview(map, art);
            result = new Ready(preview, null, millis(generated - start), millis(System.nanoTime() - generated));
        } catch (Exception e) { result = new Ready(null, message(e), 0, 0); }
        synchronized (this) { if (id == latest) { ready = result; } }
    }
    static Path findCatalog(Path raw) throws IOException {
        Path versions = raw.resolve("tilesets/lute-procgen");
        if (!Files.isDirectory(versions)) { throw new IOException("Run :util:provisionProcgen first; missing " + versions); }
        try (var paths = Files.list(versions)) {
            var revisions = paths.filter(p -> p.getFileName().toString().matches("[a-f0-9]{64}")).sorted().toList();
            if (revisions.size() == 1) { return revisions.getFirst().resolve("catalog.json"); }
            // Keep older revisions for exports. Never silently pick the newest by mtime or lexical hash.
            Path author = Path.of("procgen/authoring");
            if (Files.isDirectory(author)) {
                try (var files = Files.list(author)) {
                    var inputs = files.filter(p -> p.toString().endsWith(".json") || p.toString().endsWith(".tsx")).toList();
                    Path match = null;
                    for (var rev : revisions) {
                        boolean same = true;
                        for (var file : inputs) {
                            var installed = rev.resolve(file.getFileName());
                            if (!Files.isRegularFile(installed) || Files.mismatch(file, installed) != -1) { same = false; break; }
                        }
                        if (same) {
                            if (match != null) { match = null; break; }
                            match = rev;
                        }
                    }
                    if (match != null) { return match.resolve("catalog.json"); }
                }
            }
        }
        throw new IOException("Choose the provisioned revision with --catalog <path/to/catalog.json> (see :util:provisionProcgen output)");
    }
    synchronized Ready pollReady() { var r = ready; ready = null; return r; }
    synchronized boolean export(GeneratedMap displayed, String name) {
        if (exporting || displayed == null) { return false; }
        exporting = true;
        exports.execute(() -> {
            Exported result;
            try { result = new Exported(MapExporter.export(displayed, raw, name), null); }
            catch (Exception e) { result = new Exported(null, message(e)); }
            synchronized (this) { exported = result; }
        });
        return true;
    }
    synchronized Exported pollExport() {
        var result = exported;
        if (result != null) { exporting = false; exported = null; }
        return result;
    }
    static long millis(long nanos) { return TimeUnit.NANOSECONDS.toMillis(nanos); }
    static String message(Exception e) { return e.getMessage() != null ? e.getMessage() : e.toString(); }
    @Override public synchronized void close() {
        ++latest;
        generation.shutdownNow();
        exports.shutdownNow(); // non-daemon worker finishes transactional cleanup before JVM exit
        ready = null;
        exported = null;
    }
}
