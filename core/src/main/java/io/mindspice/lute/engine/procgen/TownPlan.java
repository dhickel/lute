package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.GeneratedMap.*;

import java.util.Arrays;
import java.util.SplittableRandom;

/** Grow neighborhoods first; the trunk roads link their courts, they don't define a grid of building plots. */
final class TownPlan {
    private final Topology t;
    private final SplittableRandom r;
    private final String form;
    private final int character, pitch;
    private final double phase;
    private final boolean crosswise;
    private final int townBottom;

    TownPlan(Topology t, String form, SplittableRandom r) {
        this.t = t;
        this.form = form;
        this.r = r;
        character = r.nextInt(3);
        pitch = 32 + t.knob * 40 / 100;
        phase = r.nextDouble(Math.PI * 2);
        crosswise = t.w >= t.h * 2 || (t.h < t.w * 2 && r.nextBoolean());
        townBottom = form.equals("quay") ? (int)(t.h * .73) - Math.min(8, t.h / 14) - t.pad : t.h - t.margin;
        Arrays.fill(t.district, (byte)-1);
        var center = divide(t.margin, t.margin, t.w - t.margin, townBottom);
        var entrance = new Cell(r.nextBoolean() ? t.margin : t.w - t.margin - 1, r.nextInt(t.margin, townBottom));
        road(entrance, center, t.pad);
        t.landmarks.add(new Landmark("town-gate", entrance));
        if (form.equals("quay")) { waterfront(center); }
    }
    private Cell divide(int l, int top, int right, int bottom) {
        int w = right - l, h = bottom - top;
        if (Math.max(w, h) > pitch + 12) {
            boolean vertical = w >= h;
            int span = vertical ? w : h;
            int split = (vertical ? l : top) + r.nextInt(span * 2 / 5, span * 3 / 5 + 1);
            var a = divide(l, top, vertical ? split : right, vertical ? bottom : split);
            var b = divide(vertical ? split : l, vertical ? top : split, right, bottom);
            if (a == null) { return b; }
            if (b == null) { return a; }
            if (character == 0 || form.equals("citadel")) {
                var crossing = vertical ? new Cell(split, a.y()) : new Cell(a.x(), split);
                road(a, crossing, t.pad);
                road(crossing, b, t.pad);
            } else { t.meander(a, b, t.pad, character == 1 ? .09 : .21); }
            return r.nextBoolean() ? a : b;
        }
        // Only occupied wards grow streets. Other parcels remain commons or countryside, not more city blocks.
        int heartX = t.w / 2, heartY = (townBottom + t.margin) / 2;
        boolean heart = l <= heartX && heartX < right && top <= heartY && heartY < bottom;
        if (!heart && !settled((l + right) * .5 / t.w, (top + bottom) * .5 / townBottom)) { return null; }
        int cx = l + w / 3 + r.nextInt(Math.max(1, w / 3));
        int cy = top + h / 3 + r.nextInt(Math.max(1, h / 3));
        var court = new Cell(cx, cy);
        int district = r.nextInt(4); // market, makers' yards, gardens, civic precinct
        for (int y = top; y < bottom; y++) {
            // The two frontages of a small ward need not have the same trade.
            int seam = Math.clamp(cx + (y - cy) / 2, l, right);
            Arrays.fill(t.district, y * t.w + l, y * t.w + seam, (byte)district);
            Arrays.fill(t.district, y * t.w + seam, y * t.w + right, (byte)((district + 1) % 4));
        }
        int rx = Math.max(3, Math.min(w / 4, 4 + r.nextInt(6)));
        int ry = Math.max(3, Math.min(h / 4, 3 + r.nextInt(4)));
        if (district == 3 || form.equals("citadel")) {
            t.box(t.walk, cx - rx, cy - ry, cx + rx, cy + ry);
            t.box(t.landmarkFloor, cx - rx + 1, cy - ry + 1, cx + rx - 1, cy + ry - 1);
        } else { t.oval(cx, cy, rx, ry, true); }
        t.landmarks.add(new Landmark("court", court));
        t.courts.add(court);
        int local = (r.nextInt(3) + character) % 3;
        if (form.equals("mill")) { local = r.nextInt(3) == 0 ? 1 : 0; }
        if (form.equals("citadel")) { local = r.nextBoolean() ? 1 : 2; }
        if (form.equals("bazaar")) { local = r.nextBoolean() ? 0 : 2; }
        var west = new Cell(l + 1, top + h / 3);
        var east = new Cell(right - 2, top + 2 * h / 3);
        var north = new Cell(l + w * 2 / 3, top + 1);
        var south = new Cell(l + w / 3, bottom - 2);
        int alley = Math.max(1, t.pad - 1);
        switch (local) {
            case 0 -> { // trading street with a fork and a blind lane into a working yard
                t.meander(west, court, t.pad, .13);
                road(court, east, t.pad);
                var elbow = new Cell(cx + rx, cy + ry);
                road(court, elbow, alley);
                road(elbow, south, alley);
            }
            case 1 -> { // perimeter walk enclosing a common; the court opens at its entrance
                int ox = (l + right) / 2, oy = (top + bottom) / 2, ax = Math.max(3, w / 3), ay = Math.max(3, h / 3);
                double start = r.nextDouble(Math.PI);
                Cell first = null, prev = null;
                for (int i = 0; i < 7; i++) {
                    double a = start + i * 2 * Math.PI / 7;
                    var corner = new Cell(ox + (int)(ax * Math.cos(a)), oy + (int)(ay * Math.sin(a)));
                    if (first == null) { first = corner; } else { road(prev, corner, alley); }
                    prev = corner;
                }
                road(prev, first, alley); road(court, first, t.pad);
            }
            default -> { // offset gate square and a fan of streets; no opposite through blocks
                var threshold = new Cell(cx, Math.min(bottom - 2, cy + ry + 2));
                road(north, court, t.pad); road(court, threshold, t.pad);
                road(threshold, west, alley); road(threshold, east, alley); road(threshold, south, alley);
            }
        }
        return court;
    }
    private boolean settled(double x, double y) {
        double u = crosswise ? x : y, v = crosswise ? y : x;
        if (form.equals("quay")) { return y > .48 || Math.abs(x - .5) < .38 - .2 * Math.cos(phase + y * 5); }
        if (form.equals("citadel")) { return Math.abs(u - .5) + .84 * Math.abs(v - .5) < .61; }
        if (form.equals("mill") || character == 0) { // ribbon settlement along a winding trade road
            return Math.abs(v - .5 - .22 * Math.sin(phase + 5 * u)) < .18 + .07 * Math.cos(phase + 9 * u);
        }
        if (character == 1) { // a green between the town's two arms
            double radius = Math.hypot((u - .5) * 1.6, (v - .5) * 2);
            return radius < .92 && (radius > .39 || u > .68);
        }
        // Twin boroughs with a saddle between them; allow an unbuilt edge around the whole settlement.
        return Math.hypot((u - .28) * 1.13, v - .38) < .32 || Math.hypot(u - .73, (v - .63) * .91) < .35;
    }
    private int shore(int x) {
        return (int)(t.h * .73 + Math.sin(phase + 7. * x / t.w) * Math.min(8, t.h / 14.));
    }
    private void waterfront(Cell center) {
        int nextPier = t.margin + 2;
        for (int x = 0; x < t.w; x++) {
            int y = shore(x);
            for (int j = y; j < t.h; j++) { t.water.set(j * t.w + x); }
            if (x < t.margin || x >= t.w - t.margin) { continue; }
            var quay = new Cell(x, y - t.pad - 2);
            t.oval(x, quay.y(), t.pad + 1, t.pad + 1, false);
            t.box(t.landmarkFloor, x, y - t.pad - 2, x, y - 1);
            if (x >= nextPier) {
                int tip = Math.min(t.h - t.margin - 1, y + 3 + r.nextInt(7));
                t.box(t.walk, x - t.pad, quay.y(), x + t.pad, tip + 1);
                t.box(t.deck, x - t.pad, y, x + t.pad, tip + 1);
                t.landmarks.add(new Landmark("pier", new Cell(x, tip)));
                nextPier += r.nextInt(14, 29);
            }
        }
        road(center, new Cell(center.x(), shore(center.x()) - t.pad - 2), t.pad);
        t.water.andNot(t.walk);
    }
    private void road(Cell a, Cell b, int radius) { t.meander(a, b, radius, 0); }
}
