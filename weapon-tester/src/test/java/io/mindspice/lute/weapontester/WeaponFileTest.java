package io.mindspice.lute.weapontester;

import io.mindspice.lute.engine.data.json.AttackAnimKey;
import io.mindspice.lute.engine.data.json.AttackDamage;
import io.mindspice.lute.engine.data.json.Knockback;
import io.mindspice.lute.engine.data.json.WeaponsData.WeaponData.CollisionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static io.mindspice.lute.weapontester.WeaponFile.Slot.*;
import static org.junit.jupiter.api.Assertions.*;

class WeaponFileTest {
    private static final String ID = "é光/~";
    private static final String BOUNDS = """
        { "type": "TRIANGLE", "x1": 32.00, "y1": 2e1, "x2": 64, "y2": 44,
          "offset_up": { "x": 0, "y": 0 }, "offset_left": { "x": 0, "y": 0 },
          "offset_down": { "x": 0, "y": 0 }, "offset_right": { "x": 0, "y": 0 } }
        """;
    private static final String ATTACK = """
        {"collision_type":"MELEE", "animation":{"speed":2.5,"frame_interval":0.1,"anim_key":"jab","sound_frame":1},
         "bounds": %s, "stats": {"hit_frame":2,"damage":{"min":11,"max":19},"cost":3,
         "cooldown_seconds":1.1234567890123456789,"knockback":{"speed_px_s":63,"direction":"ASIDE"}},
         "sounds":{"attack":"attack.wav","hit":"hit.wav"}}
        """.formatted(BOUNDS);
    private static final String WEAPON = "{\"atlas_key\":\"%s\",\"attack_stats\":{\"primary\":%s,\"secondary\":%s}}";
    private static final String SOURCE = ("\ufeff{\"atlas\":\"weapons.atlas\",\"weapons\":{\"" + ID + "\":"
        + WEAPON.formatted("melee/sword", ATTACK, ATTACK) + ",\"unarmed\":" + WEAPON.formatted("NONE", ATTACK, ATTACK)
        + "}, \"extra\": \"unchanged\"}\n").replace("\n", "\r\n");

    @TempDir Path temp;

    @Test void patchesOnlySelectedLeafTokensAndSavesTheValidatedCandidate() throws IOException {
        var path = write(SOURCE);
        var file = WeaponFile.load(path);
        var draft = file.form(ID, SECONDARY);
        draft.put("animation/anim_key", "lunge");
        draft.put("animation/speed", "3.125");
        draft.put("animation/frame_interval", "0.125");
        draft.put("animation/sound_frame", "2");
        draft.put("stats/hit_frame", "3");
        draft.put("bounds/type", "RECT");
        draft.put("bounds/x1", "32"); // equivalent; must retain 32.00
        draft.put("bounds/x2", "70.5");
        draft.put("bounds/offset_left/x", "-3.5");
        var candidate = file.candidate(ID, SECONDARY, draft);
        var chosen = candidate.data().requireWeapon(ID).attackStats().secondary();
        assertEquals(AttackAnimKey.LUNGE, chosen.animation().animKey());
        assertEquals("slash", chosen.animation().animKey().atlasKey());
        assertEquals(3.125f, chosen.animation().speed());
        assertEquals(.125f, chosen.animation().frameInterval());
        assertEquals(2, chosen.animation().soundFrame());
        assertEquals(3, chosen.stats().hitFrame());
        assertEquals(new AttackDamage.Range(11, 19), chosen.stats().damage());
        assertEquals(file.attack(ID, SECONDARY).sounds(), chosen.sounds());
        assertEquals(file.attack(ID, PRIMARY), candidate.data().requireWeapon(ID).attackStats().primary());
        assertEquals(file.data().requireWeapon("unarmed"), candidate.data().requireWeapon("unarmed"));
        assertEquals(SOURCE, Files.readString(path));

        draft.clear(); // UI edits after validation must not affect persistence.
        var updated = file.save(candidate);
        int start = SOURCE.indexOf("\"secondary\"");
        int end = SOURCE.indexOf(",\"unarmed\"");
        String expected = SOURCE.substring(0, start) + SOURCE.substring(start, end)
            .replace("\"jab\"", "\"lunge\"").replace("\"speed\":2.5", "\"speed\":3.125")
            .replace("\"frame_interval\":0.1", "\"frame_interval\":0.125")
            .replace("\"sound_frame\":1", "\"sound_frame\":2").replace("\"hit_frame\":2", "\"hit_frame\":3")
            .replace("\"TRIANGLE\"", "\"RECT\"").replace("\"x2\": 64", "\"x2\": 70.5")
            .replace("\"offset_left\": { \"x\": 0", "\"offset_left\": { \"x\": -3.5") + SOURCE.substring(end);
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), Files.readAllBytes(path));
        assertSame(candidate.data(), updated.data());
        assertEquals(candidate.data(), WeaponFile.load(path).data());
        assertEquals("32.00", updated.form(ID, SECONDARY).get("bounds/x1"));
        assertEquals("TRIANGLE", updated.form(ID, PRIMARY).get("bounds/type"));
        assertSame(updated, updated.save(updated.candidate(ID, SECONDARY, updated.form(ID, SECONDARY))));
    }

    @Test void rejectsForeignStaleAndNoOpCandidatesAfterExternalChanges() throws IOException {
        var path = write(SOURCE);
        var file = WeaponFile.load(path);
        var original = file.form(ID, PRIMARY);
        var noOp = file.candidate(ID, PRIMARY, original);
        assertSame(file, file.save(noOp));
        original.put("bounds/x1", "28");
        var edited = file.candidate(ID, PRIMARY, original);
        var other = WeaponFile.load(path);
        assertThrows(IllegalArgumentException.class, () -> other.save(edited));
        var modified = Files.getLastModifiedTime(path);
        String external = SOURCE.replace("unchanged", "different");
        Files.writeString(path, external);
        Files.setLastModifiedTime(path, modified); // same size, inode and mtime; only the bytes changed.
        for (var candidate : new WeaponFile.Candidate[]{edited, noOp}) {
            assertTrue(assertThrows(IOException.class, () -> file.save(candidate)).getMessage().contains("changed on disk"));
        }
        assertEquals(external, Files.readString(path));
        try (var children = Files.list(temp)) { assertEquals(Set.of(path), Set.copyOf(children.toList())); }
    }

    @Test void refusesSameContentReplacementAndPreservesExistingPosixPermissions() throws IOException {
        var path = write(SOURCE);
        var file = WeaponFile.load(path);
        var draft = file.form(ID, PRIMARY);
        draft.put("bounds/x1", "29");
        var edited = file.candidate(ID, PRIMARY, draft);
        var replacement = Files.writeString(temp.resolve("replacement.json"), SOURCE);
        Files.setLastModifiedTime(replacement, Files.getLastModifiedTime(path));
        Files.move(replacement, path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        assertTrue(assertThrows(IOException.class, () -> file.save(edited)).getMessage().contains("changed on disk"));
        assertEquals(SOURCE, Files.readString(path));
        if (Files.getFileStore(path).supportsFileAttributeView("posix")) {
            var expected = PosixFilePermissions.fromString("r--r-----");
            Files.setPosixFilePermissions(path, expected);
            var reloaded = WeaponFile.load(path);
            reloaded.save(reloaded.candidate(ID, PRIMARY, draft));
            assertEquals(expected, Files.getPosixFilePermissions(path));
        }
    }

    @Test void overlappingSavesCannotBothPublishFromTheSameSnapshot() throws Exception {
        var path = write(SOURCE);
        var first = WeaponFile.load(path);
        var second = WeaponFile.load(path);
        var start = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> saveAfterBarrier(first, "28", start));
            var b = pool.submit(() -> saveAfterBarrier(second, "29", start));
            boolean aSaved = a.get(5, TimeUnit.SECONDS);
            assertNotEquals(aSaved, b.get(5, TimeUnit.SECONDS));
            assertEquals(SOURCE.replaceFirst("\"x1\": 32\\.00", "\"x1\": " + (aSaved ? "28" : "29")),
                Files.readString(path));
        }
        try (var children = Files.list(temp)) { assertEquals(Set.of(path), Set.copyOf(children.toList())); }
    }

    private static boolean saveAfterBarrier(WeaponFile file, String x1, CyclicBarrier start) throws Exception {
        var draft = file.form(ID, PRIMARY);
        draft.put("bounds/x1", x1);
        var candidate = file.candidate(ID, PRIMARY, draft);
        start.await(5, TimeUnit.SECONDS);
        try {
            file.save(candidate);
            return true;
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("changed on disk"), e::toString);
            return false;
        }
    }

    @Test void leavesGeneratedCatalogueAndProjectileDefinitionsUntouched() throws IOException {
        var rawData = Files.createDirectories(temp.resolve("raw_assets/data"));
        var generatedData = Files.createDirectories(temp.resolve("assets/data"));
        var raw = Files.writeString(rawData.resolve("weapons.json"), SOURCE);
        var generated = Files.writeString(generatedData.resolve("weapons.json"), SOURCE);
        var projectileSource = "{\"projectiles\":{}}\r\n";
        var rawProjectile = Files.writeString(rawData.resolve("projectiles.json"), projectileSource);
        var generatedProjectile = Files.writeString(generatedData.resolve("projectiles.json"), projectileSource);
        var file = WeaponFile.load(raw);
        var draft = file.form(ID, PRIMARY);
        draft.put("animation/speed", "3");
        file.save(file.candidate(ID, PRIMARY, draft));
        assertEquals(SOURCE.replaceFirst("\"speed\":2\\.5", "\"speed\":3"), Files.readString(raw));
        assertEquals(SOURCE, Files.readString(generated));
        assertEquals(projectileSource, Files.readString(rawProjectile));
        assertEquals(projectileSource, Files.readString(generatedProjectile));
        try (var children = Files.list(generatedData)) {
            assertEquals(Set.of(generated, generatedProjectile), Set.copyOf(children.toList()));
        }
    }

    @Test void preservesProductionAcceptedCoordinatesWhenEditingOtherTokens() throws IOException {
        String source = SOURCE.replaceFirst("\"x\": 0, \"y\": 0", "\"x\": 1e-200, \"y\": 0e-2147483648");
        var path = write(source);
        var file = WeaponFile.load(path);
        var draft = file.form(ID, PRIMARY);
        assertSame(file, file.save(file.candidate(ID, PRIMARY, draft)));
        draft.put("bounds/offset_up/y", "1.25");
        file.save(file.candidate(ID, PRIMARY, draft));
        assertEquals(source.replaceFirst("0e-2147483648", "1.25"), Files.readString(path));
    }

    @Test void projectileTimingCanChangeButPlaceholderBoundsCannot() throws IOException {
        String bow = SOURCE.replaceFirst("MELEE", "PROJECTILE").replaceFirst("jab", "shot");
        var path = write(bow);
        var file = WeaponFile.load(path);
        assertEquals(CollisionType.PROJECTILE, file.attack(ID, PRIMARY).collisionType());
        assertEquals(CollisionType.MELEE, file.attack(ID, SECONDARY).collisionType());
        var draft = file.form(ID, PRIMARY);
        assertTrue(draft.keySet().containsAll(WeaponFile.TIMING_FIELDS));
        assertTrue(draft.keySet().containsAll(WeaponFile.STATS_FIELDS));
        assertTrue(draft.keySet().stream().noneMatch(key -> key.startsWith("bounds/")));
        draft.put("bounds/x1", "9");
        assertThrows(IllegalArgumentException.class, () -> file.candidate(ID, PRIMARY, draft));
        draft.remove("bounds/x1");
        draft.put("animation/anim_key", "jab");
        assertThrows(IllegalArgumentException.class, () -> file.candidate(ID, PRIMARY, draft));
        draft.put("animation/anim_key", "shot");
        draft.put("stats/hit_frame", "4");
        var candidate = file.candidate(ID, PRIMARY, draft);
        assertEquals(file.attack(ID, PRIMARY).bounds(), candidate.data().requireWeapon(ID).attackStats().primary().bounds());
        file.save(candidate);
        assertEquals(bow.replaceFirst("\"hit_frame\":2", "\"hit_frame\":4"), Files.readString(path));
    }

    @Test void changesBothDamageFormatsAndAllStatsWithoutRewritingAdjacentSource() throws IOException {
        // Reverse the keys and vary whitespace to show same-format edits keep the object layout.
        String range = "{ \"max\" : 19,\r\n \"min\" : 11 }";
        String source = SOURCE.replace("{\"min\":11,\"max\":19}", range);
        var path = write(source);
        var file = WeaponFile.load(path);
        var draft = file.form(ID, PRIMARY);
        draft.put(WeaponFile.DAMAGE_MIN, "13");
        var leafEdit = file.candidate(ID, PRIMARY, draft);
        assertTrue(leafEdit.hasChanges());
        file = file.save(leafEdit);
        String editedRange = range.replace("11", "13");
        String leafSource = source.replaceFirst(java.util.regex.Pattern.quote(range), editedRange);
        assertEquals(leafSource, Files.readString(path));

        draft.remove(WeaponFile.DAMAGE_MIN);
        draft.remove(WeaponFile.DAMAGE_MAX);
        draft.put(WeaponFile.DAMAGE, "23");
        draft.put("stats/cost", "7");
        draft.put("stats/hit_frame", "4");
        draft.put("stats/cooldown_seconds", "0.75");
        draft.put("stats/knockback/speed_px_s", "87.5");
        draft.put("stats/knockback/direction", "FORWARD");
        file = file.save(file.candidate(ID, PRIMARY, draft));
        String scalarSource = leafSource.replaceFirst(java.util.regex.Pattern.quote(editedRange), "23")
            .replaceFirst("\"cost\":3", "\"cost\":7").replaceFirst("\"hit_frame\":2", "\"hit_frame\":4")
            .replaceFirst("1\\.1234567890123456789", "0.75")
            .replaceFirst("\"speed_px_s\":63", "\"speed_px_s\":87.5").replaceFirst("ASIDE", "FORWARD");
        assertEquals(scalarSource, Files.readString(path));
        var stats = WeaponFile.load(path).attack(ID, PRIMARY).stats();
        assertEquals(new AttackDamage.Scalar(23), stats.damage());
        assertEquals(7, stats.cost());
        assertEquals(4, stats.hitFrame());
        assertEquals(.75f, stats.cooldownSeconds());
        assertEquals(new Knockback(87.5f, Knockback.Direction.FORWARD), stats.knockback());

        draft.put("stats/cooldown_seconds", "75e-2");
        assertFalse(file.candidate(ID, PRIMARY, draft).hasChanges());
        draft.remove(WeaponFile.DAMAGE);
        draft.put(WeaponFile.DAMAGE_MIN, "23");
        draft.put(WeaponFile.DAMAGE_MAX, "23");
        file.save(file.candidate(ID, PRIMARY, draft));
        assertEquals(scalarSource.replaceFirst("\"damage\":23", "\"damage\":{\"min\": 23, \"max\": 23}"),
            Files.readString(path));
        assertEquals(new AttackDamage.Range(23, 23), WeaponFile.load(path).attack(ID, PRIMARY).stats().damage());
    }

    @Test void rejectsInvalidStatsInEitherDamageFormat() throws IOException {
        var path = write(SOURCE);
        var file = WeaponFile.load(path);
        var invalid = Map.of(
            WeaponFile.DAMAGE_MIN, new String[]{"0", "1.0", "2147483648"},
            WeaponFile.DAMAGE_MAX, new String[]{"10", "<invalid>"},
            "stats/cost", new String[]{"-1", "2.0", "2147483648"},
            "stats/cooldown_seconds", new String[]{"0", "-1", "1e100"},
            "stats/knockback/speed_px_s", new String[]{"-1", "NaN"},
            "stats/knockback/direction", new String[]{"away", " ASIDE "});
        invalid.forEach((field, badValues) -> {
            for (String value : badValues) {
                var draft = file.form(ID, SECONDARY);
                draft.put(field, value);
                assertThrows(IllegalArgumentException.class, () -> file.candidate(ID, SECONDARY, draft), field + "=" + value);
            }
        });
        var scalar = file.form(ID, PRIMARY);
        scalar.put(WeaponFile.DAMAGE, "22");
        assertThrows(IllegalArgumentException.class, () -> file.candidate(ID, PRIMARY, scalar));
        scalar.remove(WeaponFile.DAMAGE_MIN);
        scalar.remove(WeaponFile.DAMAGE_MAX);
        for (String value : new String[]{"", "0", "3e1", "2147483648", "1,\"cost\":0"}) {
            scalar.put(WeaponFile.DAMAGE, value);
            assertThrows(IllegalArgumentException.class, () -> file.candidate(ID, PRIMARY, scalar), value);
        }
        assertEquals(SOURCE, Files.readString(path));
    }

    @Test void rejectsStrictDraftErrorsAndUsesProductionCompatibility() throws IOException {
        var path = write(SOURCE);
        var file = WeaponFile.load(path);
        var invalid = Map.of(
            "animation/anim_key", new String[]{"", " jab", "Lunge", "shot", null},
            "animation/speed", new String[]{"0", "-1", "NaN", "Infinity", "1e-1000", "1e1000", "0x1p0", "+1", "01"},
            "animation/frame_interval", new String[]{"0", "-0.01", ".1"},
            "animation/sound_frame", new String[]{"1.0", "1e0", "2147483648", "-1"},
            "stats/hit_frame", new String[]{"2.0", "-1"},
            "bounds/type", new String[]{" RECT ", "quad", "0"},
            "bounds/x2", new String[]{"32.00000001", "31", "Infinity"},
            "bounds/offset_left/y", new String[]{"1e-200", "1,2"});
        invalid.forEach((field, badValues) -> {
            for (String value : badValues) {
                var draft = file.form(ID, PRIMARY);
                draft.put(field, value);
                assertThrows(IllegalArgumentException.class, () -> file.candidate(ID, PRIMARY, draft), field + "=" + value);
            }
        });
        var unarmed = file.form("unarmed", SECONDARY);
        unarmed.put("animation/anim_key", "slash");
        assertThrows(IllegalArgumentException.class, () -> file.candidate("unarmed", SECONDARY, unarmed));
        var missing = file.form(ID, PRIMARY);
        missing.remove("animation/speed");
        assertThrows(IllegalArgumentException.class, () -> file.candidate(ID, PRIMARY, missing));
        assertEquals(SOURCE, Files.readString(path));
    }

    @Test void retainsTwirlAuthoredTimingAndLeavesFrameLimitsToRuntime() throws IOException {
        var file = WeaponFile.load(write(SOURCE));
        for (var slot : WeaponFile.Slot.values()) {
            var draft = file.form(ID, slot);
            draft.put("animation/anim_key", "twirl");
            draft.put("stats/hit_frame", "30");
            var attacks = file.candidate(ID, slot, draft).data().requireWeapon(ID).attackStats();
            var attack = slot == PRIMARY ? attacks.primary() : attacks.secondary();
            assertEquals(AttackAnimKey.TWIRL, attack.animation().animKey());
            assertEquals("jab", attack.animation().animKey().atlasKey());
            assertEquals(30, attack.stats().hitFrame());
        }
    }

    @Test void rejectsMalformedAuthoredSchemaThroughProductionReader() throws IOException {
        for (String field : new String[]{"\"atlas_key\":\"jab\",", "", "\"anim_key\":null,", "\"anim_key\":1,",
            "\"anim_key\":\"Lunge\",", "\"anim_key\":\"shot\","}) {
            assertThrows(IOException.class, () -> WeaponFile.load(write(SOURCE.replace("\"anim_key\":\"jab\",", field))), field);
        }
        for (String source : new String[]{SOURCE + "{}",
            SOURCE.replace("\"x1\": 32.00", "\"x1\": 32, \"x1\": 30"),
            SOURCE.replace("\"speed\":2.5", "\"speed\":\"2.5\""),
            SOURCE.replace("\"hit_frame\":2", "\"hit_frame\":2.0"),
            SOURCE.replace("\"hit_frame\":2", "\"hit_frame\":null"),
            SOURCE.replace("\"attack\":\"attack.wav\"", "\"attack\":123"),
            SOURCE.replace("\"TRIANGLE\"", "\" TRIANGLE \""),
            SOURCE.replace("\"MELEE\"", "\" MELEE \""),
            SOURCE.replace("\"ASIDE\"", "\" ASIDE \""),
            SOURCE.replace("\"MELEE\"", "0")}) {
            assertThrows(IOException.class, () -> WeaponFile.load(write(source)));
        }
    }

    private Path write(String source) throws IOException {
        return Files.writeString(temp.resolve("weapons.json"), source);
    }
}
