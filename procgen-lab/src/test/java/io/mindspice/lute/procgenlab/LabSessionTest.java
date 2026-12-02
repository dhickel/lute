package io.mindspice.lute.procgenlab;

import static io.mindspice.lute.engine.procgen.MapSettings.Preset.*;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.time.Duration;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class LabSessionTest extends LabFixture {
    private static LabSession.Draft draft(String seed, String w, String h) {
        return new LabSession.Draft(FOREST, seed, w, h, "45", "75", null);
    }
    private static <T> T await(Supplier<T> poll) {
        return assertTimeoutPreemptively(Duration.ofSeconds(30), () -> {
            T result;
            while ((result = poll.get()) == null) { Thread.sleep(3); }
            return result;
        });
    }
    @Test void burstKeepsOnlyLastSubmissionAndExportCapturesPublishedSnapshot() throws Exception {
        try (var session = new LabSession(raw, null)) {
            session.regenerate(draft("-3", "64", "93"));
            var old = await(session::pollReady);
            assertNull(old.error());
            session.regenerate(draft("42", "512", "512"));
            assertTrue(session.export(old.preview().map, "retained"));
            assertFalse(session.export(old.preview().map, "duplicate"));
            for (int i = 0; i < 100; i++) { session.regenerate(draft("" + i, "512", "64")); }
            var latest = await(session::pollReady);
            assertNull(latest.error());
            assertEquals(99L, latest.preview().map.settings().seed());
            var exported = await(session::pollExport);
            assertNull(exported.error());
            var replay = MapExporter.export(old.preview().map, raw, "replay");
            assertEquals(-1, Files.mismatch(replay, exported.path()));
            assertFalse(Files.exists(raw.resolve("maps/duplicate")));
        }
    }
    @Test void rejectedSubmissionClearsEarlierCompletionAndCanRecover() {
        try (var session = new LabSession(raw, null)) {
            session.regenerate(draft("-9223372036854775808", "64", "512"));
            for (var invalid : new LabSession.Draft[]{ draft("overflow", "64", "64"), draft("7", "63", "64"),
                draft("7", "64", "513"), new LabSession.Draft(FOREST, "7", "64", "64", "-1", "50", null) }) {
                assertThrows(IllegalArgumentException.class, () -> session.regenerate(invalid));
                assertNull(session.pollReady());
            }
            session.regenerate(draft("-9223372036854775808", "64", "512"));
            var recovered = await(session::pollReady);
            assertNull(recovered.error());
            assertEquals(Long.MIN_VALUE, recovered.preview().map.settings().seed());
        }
    }
    @Test void damagedInputsProduceAnActionableErrorNotAPreview() throws Exception {
        Files.writeString(revision.resolve(".art/test/post.png"), "changed");
        try (var session = new LabSession(raw, null)) {
            session.regenerate(draft("19", "64", "64"));
            var result = await(session::pollReady);
            assertNull(result.preview()); assertTrue(result.error().contains("post.png"));
            assertFalse(session.export(null, "absent"));
        }
    }
}
