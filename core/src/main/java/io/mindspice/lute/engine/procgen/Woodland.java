package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.GeneratedMap.*;

import java.util.ArrayList;
import java.util.SplittableRandom;

/** The canopy is a landscape, not a uniform bag of props. Large swales and small scallops have independent scales. */
final class Woodland {
    static void grow(Topology t, String form, SplittableRandom random) {
        var broad = new Field(t.w, t.h, random.nextInt(23, 44), random);
        var hummocks = new Field(t.w, t.h, random.nextInt(7, 13), random);
        boolean across = random.nextBoolean();
        double phase = random.nextDouble(2 * Math.PI);
        int pattern = switch (form) {
            case "heath", "wash" -> 0;
            case "ridge" -> 1;
            case "fen" -> 2;
            default -> random.nextInt(3);
        };
        for (int y = 0; y < t.h; y++) {
            for (int x = 0; x < t.w; x++) {
                double u = across ? (double)x / t.w : (double)y / t.h;
                double v = across ? (double)y / t.h : (double)x / t.w;
                double inlet = Math.abs(v - (.5 + .27 * Math.sin(phase + u * 5)));
                double relief = .69 * broad.at(x, y) + .31 * hummocks.at(x, y);
                double shade = switch (pattern) {
                    case 0 -> relief + .9 * Math.min(.3, inlet) - .23; // winding meadow belt
                    case 1 -> relief + .17 * Math.cos(phase + u * 9 + v * 5); // parallel wooded ridges
                    default -> 1.35 * relief - .18; // islands of high canopy in open heath
                };
                if (form.equals("fen") && relief < .37 && x > 1 && y > 1 && x + 2 < t.w && y + 2 < t.h) {
                    t.water.set(y * t.w + x);
                }
                if (form.equals("wash")) { shade = Math.max(.05, relief - Math.min(inlet, .4)); }
                else if (form.equals("heath")) { shade -= .11; }
                t.cover[y * t.w + x] = (byte)Math.clamp((int)(shade * 140 - t.knob * .29), 0, 100);
            }
        }
        // Best-candidate meadow sites. Attach each to its nearest predecessor, not a row/column neighbor.
        var clearings = new ArrayList<Cell>();
        int sites = Math.max(2, t.w * t.h / (2300 - t.knob * 16));
        for (int j = 0; j < sites; j++) {
            Cell best = null, parent = null;
            double score = -1;
            for (int k = 0; k < 5; k++) {
                var c = new Cell(random.nextInt(t.margin, t.w - t.margin), random.nextInt(t.margin, t.h - t.margin));
                int nearest = Integer.MAX_VALUE;
                Cell link = null;
                for (var p : clearings) {
                    int dx = p.x() - c.x(), dy = p.y() - c.y(), distance = dx * dx + dy * dy;
                    if (distance < nearest) { nearest = distance; link = p; }
                }
                double value = nearest * (1.35 - t.cover[c.x() + t.w * c.y()] / 150.);
                if (value > score) { score = value; best = c; parent = link; }
            }
            if (parent != null) { t.meander(best, parent, t.pad, .26); }
            clearings.add(best);
            t.landmarks.add(new Landmark("glade", best));
            int rx = random.nextInt(4, 10) + t.knob / 25, ry = random.nextInt(3, 8) + t.knob / 35;
            // Feather a warped clearing into the pre-existing cover. Only its center is guaranteed clear.
            for (int dy = -2 * ry; dy <= 2 * ry; dy++) {
                for (int dx = -2 * rx; dx <= 2 * rx; dx++) {
                    int x = best.x() + dx, y = best.y() + dy;
                    if (x < 1 || y < 1 || x + 1 >= t.w || y + 1 >= t.h) { continue; }
                    double d = Math.hypot((double)dx / rx, (double)dy / ry) + .8 * (hummocks.at(x, y) - .5);
                    int i = y * t.w + x;
                    t.cover[i] = (byte)Math.min(t.cover[i], Math.clamp((int)((d - .55) * 95), 0, 100));
                    if (d < .85) { t.landmarkFloor.set(i); t.walk.set(i); }
                }
            }
        }
        trails(t, clearings, across, phase, pattern, random);
        if (form.equals("fen")) {
            // Raised causeways survive flooded hollows. Leave a bank for the player's swept bounds.
            for (int i = t.walk.nextSetBit(0); i >= 0; i = t.walk.nextSetBit(i + 1)) {
                int x = i % t.w, y = i / t.w;
                for (int row = Math.max(0, y - t.pad); row <= Math.min(t.h - 1, y + t.pad); row++) {
                    t.water.clear(row * t.w + Math.max(0, x - t.pad), row * t.w + Math.min(t.w, x + t.pad + 1));
                }
            }
        }
    }

    private static void trails(Topology t, ArrayList<Cell> glades, boolean across, double phase, int pattern,
                               SplittableRandom random) {
        int length = across ? t.w : t.h, breadth = across ? t.h : t.w;
        int segments = pattern == 0 ? 8 : 4;
        Cell last = null;
        for (int j = 0; j <= segments; j++) {
            double u = (double)j / segments;
            int along = t.margin + (int)(u * (length - 2 * t.margin - 1));
            int lateral = Math.clamp((int)(breadth * (.5 + .27 * Math.sin(phase + 5 * u))), t.margin, breadth - t.margin - 1);
            var point = across ? new Cell(along, lateral) : new Cell(lateral, along);
            Cell nearest = null;
            int dist = Integer.MAX_VALUE;
            for (var c : glades) {
                int dx = c.x() - point.x(), dy = c.y() - point.y(), d = dx * dx + dy * dy;
                if (d < dist) { nearest = c; dist = d; }
            }
            if (pattern == 0) { // Long ride through the meadow with short branches into the wood.
                if (last != null) { t.meander(last, point, t.pad + 1, .07); }
                if ((j & 1) == 0) { t.meander(point, nearest, t.pad, .12); }
            } else if (j == 0 || j == segments) {
                t.meander(point, nearest, t.pad, .17);
            } else if (pattern == 1 && last != null) { // Ridge trail doubles back across the contour at an elbow.
                var elbow = across ? new Cell(point.x(), last.y()) : new Cell(last.x(), point.y());
                t.meander(last, elbow, t.pad, .04);
                t.meander(elbow, nearest, t.pad, .09);
                point = nearest;
            }
            if (j == 0 || j == segments) { t.landmarks.add(new Landmark("trailhead", point)); }
            last = point;
        }
        if (pattern == 2 && glades.size() > 2) { // Shortcuts between two arms of the old path, not another trunk road.
            for (int n = 0; n < 1 + glades.size() / 22; n++) {
                var a = glades.get(random.nextInt(glades.size()));
                var b = glades.get(random.nextInt(glades.size()));
                if (Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y()) < (length + breadth) / 3) {
                    t.meander(a, b, t.pad, .18);
                }
            }
        }
    }

    /** Interpolated random lattice sampled in tile coordinates. */
    private static final class Field {
        final int pitch, stride;
        final double[] lattice;
        Field(int w, int h, int pitch, SplittableRandom random) {
            this.pitch = pitch;
            stride = w / pitch + 2;
            lattice = new double[stride * (h / pitch + 2)];
            for (int i = 0; i < lattice.length; i++) { lattice[i] = random.nextDouble(); }
        }
        double at(int x, int y) {
            int i = x / pitch + y / pitch * stride;
            double u = smooth((double)(x % pitch) / pitch), v = smooth((double)(y % pitch) / pitch);
            return (1 - v) * ((1 - u) * lattice[i] + u * lattice[i + 1])
                 + v * ((1 - u) * lattice[i + stride] + u * lattice[i + stride + 1]);
        }
        private static double smooth(double n) { return n * n * (3 - 2 * n); }
    }
}
