package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.GeneratedMap.*;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.SplittableRandom;

/** Build semantic masks before choosing any art. The walk mask is the explorable network, not a collision oracle. */
final class Topology {
    record Block(int left, int top, int right, int bottom) {}
    final int w, h, knob, pad, margin;
    final BitSet walk = new BitSet(), landmarkFloor = new BitSet();
    final List<Landmark> landmarks = new ArrayList<>();
    final List<Block> blocks = new ArrayList<>();
    private final SplittableRandom r;

    Topology(MapSettings settings, int pad, SplittableRandom r) {
        this.r = r;
        w = settings.width();
        h = settings.height();
        knob = settings.layout();
        this.pad = pad;
        margin = pad + 3;
        if (2 * margin + 16 > Math.min(w, h)) {
            throw new IllegalArgumentException("Player/terrain scale incompatible with map extent");
        }
        switch (settings.preset()) {
            case CITY -> streets();
            case FOREST -> groves();
            case CAVE -> caverns();
            case DUNGEON -> partition(margin, margin, w - margin, h - margin);
        }
    }
    private void streets() {
        int pitch = 17 + knob * 16 / 100;
        var xs = avenues(w, pitch);
        var ys = avenues(h, pitch);
        for (int x : xs) { box(walk, x - pad, ys[0] - pad, x + pad, ys[ys.length - 1] + pad); }
        for (int y : ys) { box(walk, xs[0] - pad, y - pad, xs[xs.length - 1] + pad, y + pad); }
        for (int j = 0; j < ys.length; j++) {
            for (int i = 0; i < xs.length; i++) {
                landmarks.add(new Landmark("junction", new Cell(xs[i], ys[j])));
                if (i > 0 && j > 0) {
                    var b = new Block(xs[i - 1] + pad + 1, ys[j - 1] + pad + 1, xs[i] - pad, ys[j] - pad);
                    blocks.add(b);
                    box(landmarkFloor, b.left, b.top, b.right - 1, b.bottom - 1);
                }
            }
        }
    }
    private int[] avenues(int extent, int pitch) {
        int first = margin + r.nextInt(3), last = extent - margin - 1 - r.nextInt(3);
        int n = Math.max(1, Math.round((float) (last - first) / pitch));
        int[] axis = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            axis[i] = first + i * (last - first) / n + (i == 0 || i == n ? 0 : r.nextInt(-1, 2));
        }
        return axis;
    }
    private void groves() {
        // A branching trail tree between jittered clearing centers, with bends independent of the dressing seed.
        var grove = sites(31 - knob * 15 / 100);
        for (int j = 0; j < grove.length; j++) {
            for (int i = 0; i < grove[j].length; i++) {
                var a = grove[j][i];
                var b = parent(grove, i, j);
                if (b != null) { meander(a, b, pad, .13); }
                int rx = 3 + r.nextInt(3), ry = 3 + r.nextInt(3);
                oval(a.x(), a.y(), rx, ry, true);
                landmarks.add(new Landmark("clearing", a));
            }
        }
    }
    private void caverns() {
        // Overlapping offset lobes give chambers irregular contours. Sinuous passages occasionally close a loop.
        var chambers = sites(25);
        for (int j = 0; j < chambers.length; j++) {
            for (int i = 0; i < chambers[j].length; i++) {
                var a = chambers[j][i];
                var b = parent(chambers, i, j);
                if (b != null) { meander(a, b, pad + knob / 40, .21); }
                if (i > 0 && j > 0 && r.nextInt(3) == 0) {
                    meander(a, b == chambers[j - 1][i] ? chambers[j][i - 1] : chambers[j - 1][i], pad, .16);
                }
                int scale = 4 + knob / 17;
                oval(a.x(), a.y(), scale + r.nextInt(3), scale + r.nextInt(3), true);
                for (int k = 0; k < 4; k++) {
                    oval(a.x() + r.nextInt(-scale, scale + 1), a.y() + r.nextInt(-scale, scale + 1), scale, scale - 1,
                         true);
                }
                landmarks.add(new Landmark("chamber", a));
            }
        }
    }
    private Cell[][] sites(int pitch) {
        int cols = Math.max(2, (w - 2 * margin) / pitch), rows = Math.max(2, (h - 2 * margin) / pitch);
        Cell[][] cells = new Cell[rows][cols];
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) { cells[y][x] = new Cell(site(x, cols, w), site(y, rows, h)); }
        }
        return cells;
    }
    private int site(int i, int n, int extent) {
        int span = extent - 2 * margin;
        return margin + i * span / n + r.nextInt(span / n / 4, 3 * span / n / 4);
    }
    private Cell parent(Cell[][] sites, int i, int j) {
        if (i > 0 && (j == 0 || r.nextBoolean())) { return sites[j][i - 1]; }
        return j == 0 ? null : sites[j - 1][i];
    }
    private void meander(Cell a, Cell b, int radius, double curvature) {
        int dx = b.x() - a.x(), dy = b.y() - a.y();
        int steps = 2 * (Math.abs(dx) + Math.abs(dy));
        double bend = r.nextDouble(-curvature, curvature);
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps, k = bend * Math.sin(Math.PI * 2 * t);
            int x = (int) Math.round(a.x() + dx * t + dy * k), y = (int) Math.round(a.y() + dy * t - dx * k);
            oval(Math.clamp(x, margin, w - margin - 1), Math.clamp(y, margin, h - margin - 1), radius, radius, false);
        }
    }
    // BSP leaf rooms; sibling subtrees connect through one rectilinear dogleg.
    private Cell partition(int x, int y, int widthEnd, int heightEnd) {
        int sx = widthEnd - x, sy = heightEnd - y;
        int leaf = 39 - knob * 19 / 100;
        if (Math.max(sx, sy) > leaf) {
            boolean vertical = sx == sy ? r.nextBoolean() : sx > sy;
            int span = vertical ? sx : sy, split = r.nextInt(span * 2 / 5, span * 3 / 5 + 1);
            var a = partition(x, y, vertical ? x + split : widthEnd, vertical ? heightEnd : y + split);
            var b = partition(vertical ? x + split : x, vertical ? y : y + split, widthEnd, heightEnd);
            var turn = r.nextBoolean() ? new Cell(a.x(), b.y()) : new Cell(b.x(), a.y());
            corridor(a, turn);
            corridor(turn, b);
            return r.nextBoolean() ? a : b;
        }
        int ix = Math.max(1, sx / 5), iy = Math.max(1, sy / 5);
        int l = x + 1 + r.nextInt(ix), top = y + 1 + r.nextInt(iy);
        int right = widthEnd - 2 - r.nextInt(ix), bottom = heightEnd - 2 - r.nextInt(iy);
        box(walk, l, top, right, bottom);
        box(landmarkFloor, l, top, right, bottom);
        var center = new Cell((l + right) / 2, (top + bottom) / 2);
        landmarks.add(new Landmark("room", center));
        return center;
    }
    private void corridor(Cell a, Cell b) {
        box(walk, Math.min(a.x(), b.x()) - pad, Math.min(a.y(), b.y()) - pad, Math.max(a.x(), b.x()) + pad,
            Math.max(a.y(), b.y()) + pad);
    }
    private void oval(int x, int y, int rx, int ry, boolean landmark) {
        for (int dy = -ry; dy <= ry; dy++) {
            int dx = (int) Math.floor(rx * Math.sqrt(1. - (double) (dy * dy) / (ry * ry)));
            box(walk, x - dx, y + dy, x + dx, y + dy);
            if (landmark) { box(landmarkFloor, x - dx, y + dy, x + dx, y + dy); }
        }
    }
    private void box(BitSet mask, int l, int t, int right, int bottom) {
        l = Math.max(1, l);
        right = Math.min(w - 2, right);
        for (int y = Math.max(1, t); l <= right && y <= Math.min(h - 2, bottom); y++) {
            mask.set(y * w + l, y * w + right + 1);
        }
    }
}
