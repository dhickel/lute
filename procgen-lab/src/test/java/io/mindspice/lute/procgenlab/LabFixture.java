package io.mindspice.lute.procgenlab;

import io.mindspice.lute.engine.procgen.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.json.JsonMapper;

abstract class LabFixture {
    static final JsonMapper JSON = JsonMapper.builder().build();
    @TempDir Path temp;
    Path raw, revision;
    ProcgenCatalog catalog;
    MovementProfile movement;

    @BeforeEach void fixture() throws Exception {
        raw = Files.createDirectory(temp.resolve("raw"));
        Files.createDirectory(raw.resolve("maps"));
        Files.createDirectory(raw.resolve("data"));
        Path conf = Path.of("core/src/test/resources/data-loader");
        Files.copy(conf.resolve("data/player.json"), raw.resolve("data/player.json"));
        var settings = (tools.jackson.databind.node.ObjectNode)JSON.readTree(Files.readAllBytes(conf.resolve("game.settings.json")));
        settings.put("soundPath", "audio/").put("musicPath", "audio/"); // Standard packer's raw-tree layout.
        Files.write(raw.resolve("game.settings.json"), JSON.writeValueAsBytes(settings));
        Files.writeString(raw.resolve("fixture.tiled-project"), """
            {"propertyTypes":[{"name":"PhysicObject","type":"class","useAs":["tile"],"members":[{"name":"atlasKey","type":"string"}]}]}
            """);
        installRevision(Path.of("core/src/test/resources/procgen/inputs"));
        movement = MovementProfile.load(raw.resolve("data/player.json"), raw.resolve("game.settings.json"));
    }
    void installRevision(Path inputs) throws Exception {
        var receipt = new TreeMap<String, String>();
        try (var paths = Files.walk(inputs)) {
            for (var p : paths.filter(Files::isRegularFile).toList()) {
                if (p.getFileName().toString().equals("inventory.json")) { continue; }
                receipt.put(inputs.relativize(p).toString().replace('\\', '/'), sha(Files.readAllBytes(p)));
            }
        }
        byte[] inventory = JSON.writeValueAsBytes(receipt);
        revision = Files.createDirectories(raw.resolve("tilesets/lute-procgen").resolve(sha(inventory)));
        for (String file : receipt.keySet()) {
            Files.createDirectories(revision.resolve(file).getParent());
            Files.copy(inputs.resolve(file), revision.resolve(file));
        }
        Files.write(revision.resolve("inventory.json"), inventory);
        catalog = ProcgenCatalog.load(revision.resolve("catalog.json"));
    }
    static String sha(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
}
