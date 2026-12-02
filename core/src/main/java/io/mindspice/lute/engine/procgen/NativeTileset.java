package io.mindspice.lute.engine.procgen;

import static io.mindspice.lute.engine.procgen.CatalogLoader.require;
import static io.mindspice.lute.engine.procgen.ProcgenCatalog.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.function.Function;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

/** Reads only the untransformed static Tiled subset proved by the pack/load spike. */
final class NativeTileset {
    private final String set;
    private final int tw, th, cols, count;
    private int maxW, maxH;
    private final Map<Integer, Element> definitions = new HashMap<>();
    private final Function<String, byte[]> files;
    private final Set<String> usedImages;
    private final Image sheet;
    private record Image(String path, int w, int h) {}

    NativeTileset(String set, byte[] xml, boolean terrain, int members, int cell, Function<String, byte[]> files,
                  Set<String> usedImages) throws IOException {
        this.set = set;
        this.files = files;
        this.usedImages = usedImages;
        var root = parse(xml);
        node(root, "version tiledversion name tilewidth tileheight columns tilecount objectalignment margin spacing",
             terrain ? "image tile" : "grid tile");
        require(root.getTagName().equals("tileset") && root.getAttribute("name").equals(set), "Stale tileset name");
        require(Set.of("", "unspecified", "bottomleft").contains(root.getAttribute("objectalignment"))
                    && zero(root, "margin") && zero(root, "spacing"),
                "Unsupported tileset alignment/spacing");
        tw = integer(root, "tilewidth", 1);
        th = integer(root, "tileheight", 1);
        cols = integer(root, "columns", 0);
        count = integer(root, "tilecount", 1);
        sheet = terrain ? image(one(root, "image", true)) : null;
        if (terrain) {
            require(tw == cell && th == cell && (long) cols * cell == sheet.w && sheet.h % cell == 0
                        && count == (long) cols * (sheet.h / cell),
                    "Inconsistent grid dimensions");
        } else {
            require(cols == 0 && count == members, "Inconsistent collection dimensions");
            var grid = one(root, "grid", false);
            if (grid != null) {
                node(grid, "orientation width height", "");
                require(grid.getAttribute("orientation").equals("orthogonal"), "Unsupported grid");
                integer(grid, "width", 1);
                integer(grid, "height", 1);
            }
        }
        for (var tile : children(root, "tile")) {
            require(definitions.put(integer(tile, "id", 0), tile) == null, "Duplicate TSX local ID");
        }
    }
    Tile member(int code, String name, int local, Role role, String edge, int weight, String use) {
        boolean prop = role == Role.SOLID_PROP || role == Role.BUILDING;
        boolean solid = prop || role == Role.SOLID_TERRAIN;
        var tile = definitions.remove(local);
        require(tile != null || (sheet != null && !solid), "Missing TSX tile definition");
        if (tile != null) {
            node(tile, "id type", sheet == null ? "image objectgroup properties" : "objectgroup properties");
            require(tile.getAttribute("type").equals(prop ? "PhysicObject" : ""), "Incompatible tile class");
        }
        int srcX = 0, srcY = 0, width = tw, height = th;
        String path;
        if (sheet != null) {
            require(local < count, "localId outside sheet");
            srcX = local % cols * tw;
            srcY = local / cols * th;
            path = sheet.path;
        } else {
            var image = image(one(tile, "image", true));
            width = image.w;
            height = image.h;
            path = image.path;
            maxW = Math.max(maxW, width);
            maxH = Math.max(maxH, height);
        }
        var properties = properties(tile);
        String kind = null;
        if (prop || (solid && properties.containsKey("footprintKind"))) {
            kind = take(properties, "footprintKind", "string");
            require(kind.equals("rectangle") || kind.equals("ellipse") || (prop && kind.equals("mixed")),
                    "Invalid footprintKind: " + kind);
        }
        var fixtures = new ArrayList<Fixture>();
        var group = tile == null ? null : one(tile, "objectgroup", false);
        require(solid == (group != null), "Incompatible collision group for " + role);
        if (group != null) {
            node(group, "id draworder", "object");
            Set<Integer> ids = new HashSet<>();
            Set<String> shapes = new HashSet<>();
            for (var o : children(group, "object")) {
                node(o, "id name x y width height rotation visible" + (prop ? " type" : ""), "ellipse");
                require(ids.add(integer(o, "id", 1)) && zero(o, "rotation")
                            && (!o.hasAttribute("visible") || o.getAttribute("visible").equals("1")),
                        "Duplicate, rotated or hidden fixture");
                var ellipse = one(o, "ellipse", false);
                if (ellipse != null) { node(ellipse, "", ""); }
                String shape = ellipse == null ? "rectangle" : "ellipse";
                if (prop) {
                    String contact = o.getAttribute("type");
                    String expected = switch (contact) {
                        case "tree", "pillar", "round" -> "ellipse";
                        case "foundation" -> "rectangle";
                        default -> throw new IllegalArgumentException("Missing/invalid contact type: '" + contact + "'");
                    };
                    require(expected.equals(shape), "Object " + o.getAttribute("id") + ": " + contact + " requires " + expected);
                }
                shapes.add(shape);
                double x = coord(o, "x"), y = coord(o, "y"), w = coord(o, "width"), h = coord(o, "height");
                require(x >= 0 && y >= 0 && w > 0 && h > 0 && x + w <= width && y + h <= height,
                        "Fixture outside native image");
                fixtures.add(ellipse == null ? new Rect(x, y, w, h) : new Ellipse(x, y, w, h));
            }
            require(!fixtures.isEmpty(), "Empty solid fixture group");
            String actual = shapes.size() > 1 ? "mixed" : shapes.iterator().next();
            require(kind == null || kind.equals(actual), "footprintKind=" + kind + " conflicts with " + actual + " group");
        }
        String key = null, side = null;
        int spacing = 0, offset = 0;
        boolean reserve = false;
        if (sheet == null) {
            String reserved = take(properties, "reserveImage", "bool");
            require(reserved.equals("true") || reserved.equals("false"), "Invalid reserveImage");
            reserve = Boolean.parseBoolean(reserved);
            spacing = Integer.parseInt(take(properties, "spacingPx", "int"));
            require(spacing >= 0, "Negative spacingPx");
        }
        if (prop) {
            key = take(properties, "atlasKey", "string");
            require(path.substring(path.lastIndexOf('/') + 1).equals(key + ".png"), "atlasKey must match PNG stem");
        }
        if (role == Role.BUILDING) {
            side = take(properties, "streetSide", "string");
            offset = Integer.parseInt(take(properties, "doorOffsetPx", "int"));
            require(Set.of("n", "s", "w", "e").contains(side) && offset >= 0
                        && offset < (side.equals("n") || side.equals("s") ? width : height),
                    "Invalid street side/door offset");
        }
        require(properties.isEmpty(), "Unsupported properties " + properties.keySet());
        return new Tile(code, set, name, local, role, edge, weight, path, srcX, srcY, width, height, key, reserve,
                        spacing, side, offset, fixtures, use);
    }
    int gidSpan() { return count; } // For a grid sheet. Collections use max localId + 1 instead.
    void finish() {
        require(definitions.isEmpty(), "Unapproved TSX tile IDs " + definitions.keySet());
        require(sheet != null || (maxW == tw && maxH == th), "Collection maximum image size mismatch");
    }
    private Image image(Element e) {
        node(e, "source width height", "");
        String path = e.getAttribute("source");
        require(path.matches("\\.art/[a-z][a-z0-9-]*/[a-z][a-z0-9-]*\\.png") && usedImages.add(path),
                "Unsafe or reused image: " + path);
        var png = ByteBuffer.wrap(files.apply(path));
        int w = integer(e, "width", 1), h = integer(e, "height", 1);
        require(png.remaining() >= 33 && png.getLong() == 0x89504e470d0a1a0aL && png.getInt() == 13
                    && png.getInt() == 0x49484452 && png.getInt() == w && png.getInt() == h,
                "PNG/TSX dimension mismatch: " + path);
        return new Image(path, w, h);
    }
    private static Map<String, Element> properties(Element tile) {
        var properties = new HashMap<String, Element>();
        var element = tile == null ? null : one(tile, "properties", false);
        if (element != null) {
            node(element, "", "property");
            for (var p : children(element, "property")) {
                node(p, "name type value", "");
                require(properties.put(p.getAttribute("name"), p) == null, "Duplicate property");
            }
        }
        return properties;
    }
    private static String take(Map<String, Element> properties, String name, String type) {
        var p = properties.remove(name);
        require(p != null && p.hasAttribute("value")
                    && (p.hasAttribute("type") ? p.getAttribute("type") : "string").equals(type),
                "Missing/wrong type: " + name);
        return p.getAttribute("value");
    }
    private static boolean zero(Element e, String key) { return !e.hasAttribute(key) || coord(e, key) == 0; }
    private static float coord(Element e, String key) {
        float v = Float.parseFloat(e.getAttribute(key));
        require(Float.isFinite(v), "Nonfinite " + key);
        return v;
    }
    private static int integer(Element e, String key, int min) {
        int i = Integer.parseInt(e.getAttribute(key));
        require(i >= min, "Invalid " + key);
        return i;
    }
    private static void node(Element e, String attrs, String tags) {
        var allowed = List.of(attrs.split(" "));
        for (int i = 0; i < e.getAttributes().getLength(); i++) {
            String name = e.getAttributes().item(i).getNodeName();
            require(allowed.contains(name), "Unsupported " + e.getTagName() + " attribute " + name);
        }
        var children = List.of(tags.split(" "));
        for (var c : children(e, null)) {
            require(children.contains(c.getTagName()), "Unsupported <" + c.getTagName() + ">");
        }
    }
    private static List<Element> children(Element e, String tag) {
        var result = new ArrayList<Element>();
        for (var child = e.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element c && (tag == null || c.getTagName().equals(tag))) { result.add(c); }
        }
        return result;
    }
    private static Element one(Element e, String tag, boolean required) {
        var cs = children(e, tag);
        require(cs.size() == 1 || (!required && cs.isEmpty()), "Expected one <" + tag + ">");
        return cs.isEmpty() ? null : cs.getFirst();
    }
    private static Element parse(byte[] data) throws IOException {
        try {
            var f = DocumentBuilderFactory.newInstance();
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            f.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            f.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            return f.newDocumentBuilder().parse(new ByteArrayInputStream(data)).getDocumentElement();
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("Invalid static TSX: " + e.getMessage(), e);
        }
    }
}
