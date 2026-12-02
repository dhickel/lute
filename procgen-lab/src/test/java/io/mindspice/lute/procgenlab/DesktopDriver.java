package io.mindspice.lute.procgenlab;

import static org.junit.jupiter.api.Assertions.*;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/** Real LWJGL render loop. The script interacts through the installed InputProcessor, reads labels and captures
 * the finished backbuffer before swap. No test setters, alternate renderer or fake generator. */
final class DesktopDriver extends ApplicationAdapter {
    final ProcgenLab app;
    private final Consumer<DesktopDriver> script;
    final AtomicReference<Throwable> failure = new AtomicReference<>();
    private final BlockingQueue<FutureTask<?>> steps = new LinkedBlockingQueue<>();
    private final Map<String, Integer> live = new TreeMap<>();
    private final Map<String, Integer> peaks = new TreeMap<>();
    private GL20 original;
    private long lastDraw, lastFrame, frameInterval;
    private long maxDraw;
    private volatile boolean completed;
    private int uploadsBeforeFailure = -1;
    private boolean failUpload;
    DesktopDriver(ProcgenLab app, Consumer<DesktopDriver> script) { this.app = app; this.script = script; }
    @Override public void create() {
        original = Gdx.gl20;
        // Count actual allocations/deletions, including unmanaged Pixmap uploads not counted by Texture's managed list.
        Gdx.gl = Gdx.gl20 = (GL20)Proxy.newProxyInstance(GL20.class.getClassLoader(), new Class<?>[]{GL20.class}, (p, method, args) -> {
            Object value = method.invoke(original, args);
            String op = method.getName();
            // Single simulated driver error after a real allocation/upload, for transactional replacement testing.
            if (op.equals("glTexImage2D") && uploadsBeforeFailure > 0 && --uploadsBeforeFailure == 0) { failUpload = true; }
            if (op.equals("glGetError") && failUpload) { failUpload = false; return GL20.GL_OUT_OF_MEMORY; }
            for (var type : TYPES) {
                if (op.equals(type.make) || op.equals(type.free)) {
                    int count = live.merge(type.name, op.equals(type.make) ? 1 : -1, Integer::sum);
                    peaks.merge(type.name, count, Math::max);
                    break;
                }
            }
            return value;
        });
        app.create();
        Thread.ofPlatform().daemon().name("lab-ui-script").start(() -> {
            try { script.accept(this); completed = true; }
            catch (Throwable t) { failure.set(t); }
            finally { Gdx.app.exit(); }
        });
    }
    private record Allocation(String name, String make, String free) {}
    private static final List<Allocation> TYPES = List.of(new Allocation("textures", "glGenTexture", "glDeleteTexture"),
        new Allocation("programs", "glCreateProgram", "glDeleteProgram"), new Allocation("shaders", "glCreateShader", "glDeleteShader"),
        new Allocation("buffers", "glGenBuffer", "glDeleteBuffer"));
    @Override public void resize(int w, int h) { app.resize(w, h); }
    @Override public void render() {
        long start = System.nanoTime();
        frameInterval = start - lastFrame; lastFrame = start;
        app.render(); Gdx.gl.glFinish();
        lastDraw = System.nanoTime() - start;
        maxDraw = Math.max(maxDraw, lastDraw);
        var task = steps.poll();
        if (task != null) { task.run(); }
    }
    @Override public void dispose() {
        app.dispose();
        Gdx.gl = Gdx.gl20 = original;
        if (!completed) { failure.compareAndSet(null, new AssertionError("Desktop closed before script finished")); }
        if (failure.get() == null && !live.values().stream().allMatch(n -> n == 0)) {
            failure.set(new AssertionError("GL objects after close: " + live));
        }
    }
    <T> T frame(Callable<T> action) throws Exception {
        var task = new FutureTask<>(action); steps.add(task); return task.get(30, TimeUnit.SECONDS);
    }
    Map<String, Integer> live() throws Exception { return frame(() -> Map.copyOf(live)); }
    Map<String, Integer> peaks() throws Exception { return frame(() -> Map.copyOf(peaks)); }
    long resetMaxFrame() throws Exception { return frame(() -> { long n = maxDraw; maxDraw = 0; return n; }); }
    double[] times() throws Exception { return frame(() -> new double[]{lastDraw / 1e6, frameInterval / 1e6}); }
    private static InputProcessor input() { return Gdx.input.getInputProcessor(); }
    private static Actor actor(String id) {
        var mux = (InputMultiplexer)input();
        var stage = (Stage)mux.getProcessors().peek();
        Actor a = stage.getRoot().findActor(id); assertNotNull(a, id); return a;
    }
    String label(String id) throws Exception { return frame(() -> ((Label)actor(id)).getText().toString()); }
    String text(String id) throws Exception { return frame(() -> ((TextField)actor(id)).getText()); }
    private static void press(String id) {
        var a = actor(id);
        // Two button events can occur between frames. Resolve any new status-label wrapping before hit testing.
        var ancestors = new ArrayDeque<Actor>();
        for (Actor parent = a; parent != null; parent = parent.getParent()) { ancestors.push(parent); }
        for (var parent : ancestors) { if (parent instanceof com.badlogic.gdx.scenes.scene2d.utils.Layout layout) { layout.validate(); } }
        var xy = a.localToScreenCoordinates(new Vector2(a.getWidth() * .5f, a.getHeight() * .5f));
        int x = (int)xy.x, y = (int)xy.y;
        var stage = a.getStage();
        var point = stage.screenToStageCoordinates(new Vector2(x, y));
        var hit = stage.hit(point.x, point.y, true);
        assertTrue(hit != null && hit.isDescendantOf(a), () -> id + " at " + xy + " (" + a.getWidth() + "x" + a.getHeight() + ", " + a.getTouchable() + ") hit " + (hit == null ? null : hit.getClass()));
        input().touchDown(x, y, 0, Input.Buttons.LEFT); input().touchUp(x, y, 0, Input.Buttons.LEFT);
    }
    void click(String id) throws Exception { frame(() -> { press(id); return null; }); }
    void chooseKit(int index) throws Exception {
        frame(() -> {
            press("biome");
            key(Input.Keys.HOME);
            for (int i = 0; i < index; i++) { key(Input.Keys.DOWN); }
            key(Input.Keys.ENTER);
            assertEquals(index, ((SelectBox<?>)actor("biome")).getSelectedIndex(), "kit menu");
            return null;
        });
        // Scene2D leaves the closing menu in the hit-test tree during its fade-out.
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (frame(() -> ((SelectBox<?>)actor("biome")).getScrollPane().hasParent())) {
            assertTrue(System.nanoTime() < until, "kit menu didn't dismiss");
        }
    }
    private static void key(int key) { input().keyDown(key); input().keyUp(key); }
    void rejectReplacement() throws Exception { frame(() -> { uploadsBeforeFailure = 2; press("generate"); return null; }); }
    void type(String id, String value) throws Exception {
        frame(() -> {
            press(id);
            input().keyDown(Input.Keys.END); input().keyUp(Input.Keys.END);
            int n = ((TextField)actor(id)).getText().length();
            for (int i = 0; i < n; i++) { input().keyTyped('\b'); }
            for (char c : value.toCharArray()) { input().keyTyped(c); }
            assertEquals(value, ((TextField)actor(id)).getText(), id); return null;
        });
    }
    void waitLabel(String id, String fragment) throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(15); String value;
        do { value = label(id); if (value.contains(fragment)) { return; } Thread.sleep(12); } while (System.nanoTime() < until);
        fail(id + " expected '" + fragment + "', got '" + value + "'; status: " + label("status"));
    }
    void generateThenExport() throws Exception { frame(() -> { press("generate"); press("export"); return null; }); }
    void drag(int dx, int dy) throws Exception {
        frame(() -> {
            int x = Gdx.graphics.getWidth() / 2, y = Gdx.graphics.getHeight() / 2;
            input().touchDown(x, y, 0, Input.Buttons.LEFT); input().touchDragged(x + dx, y + dy, 0);
            input().touchUp(x + dx, y + dy, 0, Input.Buttons.LEFT); return null;
        });
    }
    void wheel() throws Exception {
        frame(() -> {
            input().mouseMoved(Gdx.graphics.getWidth() / 2, Gdx.graphics.getHeight() / 2);
            assertTrue(input().scrolled(0, -2)); return null;
        });
    }
    void capture(Path file) throws Exception {
        frame(() -> {
            var pix = screen();
            try { var png = new PixmapIO.PNG(); try { png.write(Gdx.files.absolute(file.toString()), pix); } finally { png.dispose(); } }
            finally { pix.dispose(); } return null;
        });
    }
    static Pixmap screen() {
        return Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
    }
}
