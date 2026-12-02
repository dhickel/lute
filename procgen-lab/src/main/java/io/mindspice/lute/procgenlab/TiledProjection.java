package io.mindspice.lute.procgenlab;

import io.mindspice.lute.engine.procgen.GeneratedMap;
import io.mindspice.lute.engine.procgen.GeneratedMap.Layer;
import io.mindspice.lute.engine.procgen.ProcgenCatalog.Tile;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

/** Builds the TMX and its external dependencies together, so that projection and placement share one GID table. */
final class TiledProjection {
    private final GeneratedMap map;
    private final int w, h;
    private final int[] gids;
    private final DocumentBuilder xml;

    TiledProjection(GeneratedMap map) throws IOException {
        this.map = map;
        w = map.settings().width();
        h = map.settings().height();
        gids = new int[map.catalog().tiles().size() + 1];
        try {
            var f = DocumentBuilderFactory.newInstance();
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            f.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            f.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            xml = f.newDocumentBuilder();
        } catch (ParserConfigurationException e) { throw new IOException("Cannot initialize TSX reader", e); }
    }

    void write(Path stage, Map<String, byte[]> inputs, String name) throws IOException {
        Path objects = Files.createDirectory(stage.resolve("objects"));
        Files.writeString(objects.resolve("pack.json"), """
            {"combineSubdirectories":true,"rotation":false,"stripWhitespaceX":false,"stripWhitespaceY":false,
             "flattenPaths":false,"useIndexes":true,"ignoreBlankImages":false}
            """);
        var doc = xml.newDocument();
        var root = doc.createElement("map");
        doc.appendChild(root);
        root.setAttribute("version", "1.10");
        root.setAttribute("orientation", "orthogonal");
        root.setAttribute("renderorder", "right-down");
        root.setAttribute("infinite", "0");
        dimensions(root, w, h);
        root.setAttribute("tilewidth", Integer.toString(map.catalog().cellSize()));
        root.setAttribute("tileheight", Integer.toString(map.catalog().cellSize()));
        tilesets(root, inputs, objects);
        tileLayer(root, Layer.FLOOR, "Floor", 1);
        tileLayer(root, Layer.WALL_CORE, "Wall Core", 2);
        tileLayer(root, Layer.WALL_EDGE, "Wall Edge", 3);
        tileLayer(root, Layer.DECOR, "Decor", 4);
        var group = child(root, "objectgroup");
        group.setAttribute("id", "5");
        group.setAttribute("name", "Objects");
        int id = 1;
        for (var placement : map.objects()) {
            var object = child(group, "object");
            object.setAttribute("id", Integer.toString(id++));
            object.setAttribute("gid", Integer.toString(gids[placement.tile().code()]));
            object.setAttribute("x", Double.toString(placement.x()));
            object.setAttribute("y", Double.toString(placement.bottom()));
            dimensions(object, placement.tile().width(), placement.tile().height());
        }
        root.setAttribute("nextlayerid", "6");
        root.setAttribute("nextobjectid", Integer.toString(id));
        save(doc, stage.resolve(name + ".tmx"));
    }

    private void tilesets(Element root, Map<String, byte[]> inputs, Path objects) throws IOException {
        var used = new BitSet(gids.length);
        for (var layer : Layer.values()) {
            for (int y = 0; y < h; y++) {
                MapExporter.checkInterrupted();
                for (int x = 0; x < w; x++) {
                    var t = map.tile(layer, x, y);
                    if (t != null) { used.set(t.code()); }
                }
            }
        }
        map.objects().forEach(p -> used.set(p.tile().code()));
        var bySet = new HashMap<String, Map<Integer, Tile>>();
        for (var t : map.catalog().tiles()) {
            if (used.get(t.code())) { bySet.computeIfAbsent(t.set(), k -> new HashMap<>()).put(t.localId(), t); }
        }
        int first = 1;
        for (var set : map.catalog().sets()) {
            var members = bySet.get(set.name());
            if (members == null) { continue; }
            if ((long) first + set.gidSpan() > 1 << 28) { throw new IOException("Untransformed GID space exhausted at " + set.name()); }
            for (var t : members.values()) { gids[t.code()] = first + t.localId(); }
            var ref = child(root, "tileset");
            ref.setAttribute("firstgid", Integer.toString(first));
            first += set.gidSpan();
            if (set.terrain()) {
                ref.setAttribute("source", "../../tilesets/lute-procgen/" + map.catalog().revision() + "/" + set.tsx());
            } else {
                projectCollection(set.tsx(), members, inputs, objects);
                ref.setAttribute("source", "objects/" + set.tsx());
            }
        }
    }

    private void projectCollection(String tsx, Map<Integer, Tile> members, Map<String, byte[]> inputs, Path objects) throws IOException {
        Document doc;
        try { doc = xml.parse(new ByteArrayInputStream(inputs.get(tsx))); }
        catch (SAXException e) { throw new IOException("Invalid " + tsx, e); }
        var root = doc.getDocumentElement();
        var definitions = root.getElementsByTagName("tile");
        int maxW = 0, maxH = 0;
        for (int i = definitions.getLength() - 1; i >= 0; i--) {
            var element = (Element)definitions.item(i);
            var tile = members.get(Integer.parseInt(element.getAttribute("id")));
            if (tile == null) { root.removeChild(element); continue; }
            // Keep the authored tile subtree, including its native <ellipse/> or rectangle objects.
            // A map-local collection only prunes unused tiles and rebases the surviving images.
            var image = (Element)element.getElementsByTagName("image").item(0);
            String file = Path.of(tile.image()).getFileName().toString(); // authenticated unique atlas-key basename
            image.setAttribute("source", file);
            Files.write(objects.resolve(file), inputs.get(tile.image()), StandardOpenOption.CREATE_NEW);
            maxW = Math.max(maxW, tile.width());
            maxH = Math.max(maxH, tile.height());
        }
        root.setAttribute("tilecount", Integer.toString(members.size()));
        root.setAttribute("tilewidth", Integer.toString(maxW));
        root.setAttribute("tileheight", Integer.toString(maxH));
        save(doc, objects.resolve(tsx));
    }

    private void tileLayer(Element root, Layer key, String name, int id) throws IOException {
        var layer = child(root, "layer");
        layer.setAttribute("id", Integer.toString(id));
        layer.setAttribute("name", name);
        dimensions(layer, w, h);
        var data = child(layer, "data");
        data.setAttribute("encoding", "csv");
        var csv = new StringBuilder(w * h * 3);
        for (int y = 0; y < h; y++) {
            MapExporter.checkInterrupted();
            csv.append('\n');
            for (int x = 0; x < w; x++) {
                var tile = map.tile(key, x, y);
                csv.append(tile == null ? 0 : gids[tile.code()]);
                if (x + 1 < w || y + 1 < h) { csv.append(','); }
            }
        }
        data.setTextContent(csv.append('\n').toString());
    }

    private static void dimensions(Element e, int width, int height) {
        e.setAttribute("width", Integer.toString(width));
        e.setAttribute("height", Integer.toString(height));
    }
    private static Element child(Element parent, String tag) {
        var e = parent.getOwnerDocument().createElement(tag);
        parent.appendChild(e);
        return e;
    }
    private static void save(Document doc, Path path) throws IOException {
        try {
            var transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.transform(new DOMSource(doc), new StreamResult(path.toFile()));
        } catch (TransformerException e) { throw new IOException("Cannot write " + path, e); }
    }
}
