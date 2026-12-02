package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.ProcgenTest.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;

/** Builds disposable content-addressed revisions with the same receipt format as provision.py. */
final class CatalogFixtures {
    private final Path temp;
    private final Map<String, byte[]> inputs = new TreeMap<>();
    CatalogFixtures(Path temp) throws Exception {
        this.temp = temp;
        Path source = Path.of("core/src/test/resources/procgen/inputs");
        try (var paths = Files.walk(source)) {
            for (var p : paths.filter(Files::isRegularFile).toList()) {
                var key = new StringJoiner("/");
                for (Path part : source.relativize(p)) { key.add(part.toString()); }
                inputs.put(key.toString(), Files.readAllBytes(p));
            }
        }
    }
    Path revision(String file, String... replacements) throws Exception {
        var payload = new TreeMap<>(inputs);
        if (file != null) {
            String text = new String(payload.get(file), java.nio.charset.StandardCharsets.UTF_8);
            for (int i = 0; i < replacements.length; i += 2) {
                check(text.contains(replacements[i]), "bad fixture mutation: " + replacements[i]);
                text = text.replace(replacements[i], replacements[i + 1]);
            }
            payload.put(file, text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        var receipt = new TreeMap<String, String>();
        for (var e : payload.entrySet()) { receipt.put(e.getKey(), sha(e.getValue())); }
        var inventory =
            (CatalogLoader.JSON.writeValueAsString(receipt) + "\n").getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Path revision = temp.resolve(sha(inventory));
        payload.put("inventory.json", inventory);
        for (var e : payload.entrySet()) {
            var target = revision.resolve(e.getKey());
            Files.createDirectories(target.getParent());
            Files.write(target, e.getValue());
        }
        return revision.resolve("catalog.json");
    }
    private static String sha(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    void rejectsBadRevisions() throws Exception {
        for (String[] change :
             List.of(new String[] {"things.tsx", "type=\"PhysicObject\"", "type=\"AnimatedPhysicObject\""},
                     new String[] {"things.tsx", "id=\"1\" name=\"foot\"", "id=\"1\" rotation=\"45\""},
                     new String[] {"things.tsx", "value=\"post\"", "value=\"unknown\""},
                     new String[] {"things.tsx", "<ellipse/>", "<polygon points=\"0,0 1,0 1,1\"/>"},
                     new String[] {"things.tsx", "<ellipse/>", "<ellipse/><ellipse/>"},
                     new String[] {"things.tsx", ".art/test/speck.png", "../../escape.png"},
                     new String[] {"things.tsx", "speck.png\" width=\"12\"", "speck.png\" width=\"11\""},
                     new String[] {"catalog.json", "\"weight\": 3", "\"weight\": 0"},
                     new String[] {"catalog.json", "\"bed:base-b\": 1", "\"bed:missing\": 1"},
                     new String[] {"catalog.json", "\"localId\": 1,", "\"localId\": 0,"},
                     new String[] {"catalog.json", "\"cellSize\": 16", "\"cellSize\": 12, \"cellSize\": 16"})) {
            Path bad = revision(change[0], change[1], change[2]);
            reject(() -> ProcgenCatalog.load(bad), change[0]);
        }
        Path path = revision(null);
        Files.writeString(path.getParent().resolve("stone.tsx"), "changed");
        reject(() -> ProcgenCatalog.load(path), "SHA-256 mismatch");
        Files.delete(path.getParent().resolve("stone.tsx"));
        reject(() -> ProcgenCatalog.load(path), "Missing regular file");
        Files.writeString(path.getParent().resolve("inventory.json"), "{}");
        reject(() -> ProcgenCatalog.load(path), "Revision");
    }
    static void erase(Path root) throws IOException {
        try (var paths = Files.walk(root)) {
            for (var p : paths.sorted(Comparator.reverseOrder()).toList()) { Files.delete(p); }
        }
    }
}
