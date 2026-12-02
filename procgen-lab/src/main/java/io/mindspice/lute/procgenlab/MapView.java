package io.mindspice.lute.procgenlab;

import static io.mindspice.lute.engine.procgen.GeneratedMap.Layer.*;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.Disposable;
import io.mindspice.lute.engine.procgen.GeneratedMap.Layer;
import io.mindspice.lute.engine.procgen.ProcgenCatalog.Rect;

/** All methods are GL-thread-only. Camera coordinates are Tiled pixels, top-left / Y down. */
final class MapView implements Disposable {
    private final SpriteBatch batch = new SpriteBatch(4096);
    private final Matrix4 projection = new Matrix4();
    private Preview current;
    private Texture atlas, overview, mask;
    private TextureRegion[] regions;
    private TextureRegion white;
    private int screenX, width = 1, height = 1;
    private double cx, cy, scale = 1;
    private boolean fitted = true;
    boolean collision;

    void install(Preview next) {
        // Do not advance the effective map until every required upload has succeeded.
        Texture newAtlas = null, newOverview = null, newMask = null;
        try {
            if (atlas == null) {
                newAtlas = upload(next.art.atlas.w(), next.art.atlas.h(), Pixmap.Format.RGBA8888, next.art.atlas.rgba());
                regions = new TextureRegion[next.art.regions.length];
                for (int i = 1; i < regions.length; i++) {
                    var r = next.art.regions[i];
                    regions[i] = new TextureRegion(newAtlas, r.x, r.y, r.width, r.height);
                }
                white = new TextureRegion(newAtlas, 0, newAtlas.getHeight() - 1, 1, 1);
            }
            var image = next.overview;
            newOverview = upload(image.w(), image.h(), Pixmap.Format.RGBA8888, image.rgba());
            newOverview.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            newMask = upload(image.w(), image.h(), Pixmap.Format.Alpha, next.mask);
        } catch (RuntimeException e) {
            if (newAtlas != null) { white = null; regions = null; newAtlas.dispose(); }
            if (newOverview != null) { newOverview.dispose(); }
            if (newMask != null) { newMask.dispose(); }
            throw e;
        }
        if (newAtlas != null) { atlas = newAtlas; }
        if (overview != null) { overview.dispose(); mask.dispose(); }
        overview = newOverview;
        mask = newMask;
        current = next;
        fit();
    }
    private static Texture upload(int w, int h, Pixmap.Format format, byte[] bytes) {
        var pixmap = new Pixmap(w, h, format);
        try {
            BufferUtils.copy(bytes, 0, pixmap.getPixels(), bytes.length);
            var t = new Texture(pixmap);
            int error = Gdx.gl.glGetError();
            if (error != GL20.GL_NO_ERROR) {
                t.dispose();
                throw new IllegalStateException("GL texture upload " + w + "x" + h + " failed: 0x" + Integer.toHexString(error));
            }
            return t;
        } finally { pixmap.dispose(); }
    }
    void resize(int x, int w, int h) {
        screenX = x; width = Math.max(1, w); height = Math.max(1, h);
        if (fitted) { fit(); } else { clamp(); }
    }
    private double fitScale() {
        return Math.min((double)width / (current.w * current.cell), (double)height / (current.h * current.cell));
    }
    void fit() {
        if (current == null) { return; }
        scale = fitScale();
        cx = current.w * current.cell * .5; cy = current.h * current.cell * .5;
        fitted = true;
    }
    void nativeZoom() {
        if (current != null) { scale = 1; fitted = false; clamp(); }
    }
    void zoom(int screenPx, int screenPy, float steps) {
        if (current == null) { return; }
        double next = Math.clamp(scale * Math.pow(1.35, -steps), Math.min(1, fitScale()), 8);
        cx += (screenPx - screenX - width * .5) * (1 / scale - 1 / next);
        cy += (screenPy - height * .5) * (1 / scale - 1 / next);
        scale = next; fitted = false; clamp();
    }
    void pan(int dx, int dy) { cx -= dx / scale; cy -= dy / scale; fitted = false; clamp(); }
    private void clamp() {
        if (current == null) { return; }
        cx = bound(cx, current.w * current.cell, width / scale);
        cy = bound(cy, current.h * current.cell, height / scale);
    }
    private static double bound(double center, double world, double span) {
        return span >= world ? world * .5 : Math.clamp(center, span * .5, world - span * .5);
    }
    void draw() {
        if (current == null) { return; }
        HdpiUtils.glViewport(screenX, 0, width, height);
        double vw = width / scale, vh = height / scale;
        // Snap at native zoom so each source texel occupies exactly one screen pixel.
        double left = cx - vw * .5, top = cy - vh * .5;
        if (scale == 1) { left = Math.rint(left); top = Math.rint(top); }
        batch.setProjectionMatrix(projection.setToOrtho2D((float)left, (float)-(top + vh), (float)vw, (float)vh));
        batch.begin();
        if (scale * current.cell <= CatalogArt.LOD) {
            int w = current.w * current.cell, h = current.h * current.cell;
            batch.draw(overview, 0, -h, w, h);
            if (collision) { tint(); batch.draw(mask, 0, -h, w, h); }
        } else {
            detail(left, top, left + vw, top + vh);
        }
        batch.setColor(Color.WHITE);
        batch.end();
    }
    private void detail(double l, double t, double r, double b) {
        var p = current;
        int cell = p.cell;
        int x0 = Math.max(0, (int)Math.floor(l / cell)), y0 = Math.max(0, (int)Math.floor(t / cell));
        int x1 = Math.min(p.w, (int)Math.ceil(r / cell)), y1 = Math.min(p.h, (int)Math.ceil(b / cell));
        tiles(FLOOR, x0, y0, x1, y1);
        tiles(WALL_CORE, x0, y0, x1, y1);
        tiles(WALL_EDGE, x0, y0, x1, y1);
        objects(l, t, r, b, false);
        tiles(DECOR, Math.max(0, x0 - p.maxWidth / cell), y0, x1, Math.min(p.h, y1 + p.maxHeight / cell));
        if (!collision) { return; }
        tint();
        // Bottom-left anchored terrain fixture scaling can extend left-owned cells rightward or upward.
        int start = Math.max(0, x0 - (int)Math.ceil(p.map.movement().terrainScaleX()));
        int end = Math.min(p.h, y1 + (int)Math.ceil(p.map.movement().terrainScaleY()));
        for (int y = y0; y < end; y++) {
            for (int x = start; x < x1; x++) {
                var wall = p.map.tile(WALL_CORE, x, y);
                if (wall != null) {
                    for (int i = 0; i < wall.fixtures().size(); i++) { fixture(p.map.terrainFixture(x, y, i)); }
                }
            }
        }
        objects(l, t, r, b, true);
    }
    private void tiles(Layer layer, int x0, int y0, int x1, int y1) {
        for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) {
                var tile = current.map.tile(layer, x, y);
                if (tile != null) { batch.draw(regions[tile.code()], x * current.cell, -(y + 1) * current.cell); }
            }
        }
    }
    private void objects(double l, double t, double r, double b, boolean fixtures) {
        for (int i = current.firstObject(t); i < current.sorted.length; i++) {
            var p = current.sorted[i];
            if (p.bottom() > b + current.maxHeight) { break; }
            if (p.x() >= r || p.x() + p.tile().width() <= l || p.bottom() - p.tile().height() >= b) { continue; }
            if (fixtures) {
                for (int j = 0; j < p.tile().fixtures().size(); j++) { fixture(p.fixture(j)); }
            } else { batch.draw(regions[p.tile().code()], (float)p.x(), -(float)p.bottom()); }
        }
    }
    private void tint() { batch.setColor(1f, .18f, .36f, .53f); }
    private void fixture(Rect r) { batch.draw(white, (float)r.x(), -(float)r.bottom(), (float)r.width(), (float)r.height()); }
    @Override public void dispose() {
        batch.dispose();
        white = null; regions = null; current = null;
        if (overview != null) { overview.dispose(); mask.dispose(); }
        if (atlas != null) { atlas.dispose(); }
    }
}
