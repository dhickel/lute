package io.mindspice.lute.procgenlab;

import io.mindspice.lute.engine.procgen.ProcgenCatalog;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import javax.imageio.ImageIO;
import tools.jackson.databind.json.JsonMapper;

/** CPU-only atlas of approved native crops. No pack directory, game atlas or GL context required. */
final class CatalogArt {
    static final int LOD = 4; // overview pixels per cell
    final BufferedImage[] mini;
    final Rectangle[] regions;
    final Pixels atlas;

    record Pixels(int w, int h, byte[] rgba) {
        static Pixels from(BufferedImage image) {
            int w = image.getWidth(), h = image.getHeight();
            var bytes = new byte[Math.multiplyExact(Math.multiplyExact(w, h), 4)];
            int[] row = new int[w];
            int i = 0;
            for (int y = 0; y < h; y++) {
                image.getRGB(0, y, w, 1, row, 0, w);
                for (int argb : row) {
                    bytes[i++] = (byte)(argb >> 16);
                    bytes[i++] = (byte)(argb >> 8);
                    bytes[i++] = (byte)argb;
                    bytes[i++] = (byte)(argb >> 24);
                }
            }
            return new Pixels(w, h, bytes);
        }
    }

    CatalogArt(ProcgenCatalog catalog, io.mindspice.lute.engine.procgen.MapSettings settings) throws IOException {
        // Only the selected palette is uploaded. Pack tall silhouettes first to avoid tall nearly-empty shelves.
        var tiles = catalog.palette(settings).stream().sorted(java.util.Comparator.comparingInt(ProcgenCatalog.Tile::height).reversed()).toList();
        int count = catalog.tiles().size() + 1;
        mini = new BufferedImage[count];
        regions = new Rectangle[count];
        long area = tiles.stream().mapToLong(t -> (long)t.width() * t.height()).sum();
        int width = Math.max(tiles.stream().mapToInt(ProcgenCatalog.Tile::width).max().orElseThrow(),
                             (int)Math.ceil(Math.sqrt(area)));
        int x = 0, y = 0, shelf = 1;
        for (var t : tiles) {
            if (x + t.width() > width) { x = 0; y += shelf; shelf = 0; }
            regions[t.code()] = new Rectangle(x, y, t.width(), t.height());
            x += t.width();
            shelf = Math.max(shelf, t.height());
        }
        // The fixture shader samples (u=0, v=1): reserve a white corner texel outside every crop.
        var sheet = new BufferedImage(width, y + shelf + 1, BufferedImage.TYPE_INT_ARGB);
        sheet.setRGB(0, sheet.getHeight() - 1, 0xffffffff);
        var g = sheet.createGraphics();
        try {
            g.setComposite(AlphaComposite.Src);
            var dir = catalog.directory();
            byte[] inventory = Files.readAllBytes(dir.resolve("inventory.json"));
            if (!sha(inventory).equals(catalog.revision())) { throw new IOException("Changed inventory: " + dir); }
            var hashes = JsonMapper.builder().build().readTree(inventory);
            var sources = new HashMap<String, BufferedImage>();
            for (var t : tiles) {
                var source = sources.get(t.image());
                if (source == null) {
                    var path = dir.resolve(t.image());
                    if (!path.equals(path.toRealPath())) { throw new IOException("Symlink: " + path); }
                    byte[] png = Files.readAllBytes(path);
                    if (!sha(png).equals(hashes.required(t.image()).asString())) { throw new IOException("Changed art: " + path); }
                    source = ImageIO.read(new ByteArrayInputStream(png));
                    if (source == null) { throw new IOException("Cannot decode " + path); }
                    sources.put(t.image(), source);
                }
                var crop = source.getSubimage(t.sourceX(), t.sourceY(), t.width(), t.height());
                var region = regions[t.code()];
                g.drawImage(crop, region.x, region.y, null);
                int w = Math.max(1, Math.round((float)t.width() * LOD / catalog.cellSize()));
                int h = Math.max(1, Math.round((float)t.height() * LOD / catalog.cellSize()));
                mini[t.code()] = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
                Graphics2D small = mini[t.code()].createGraphics();
                try { small.drawImage(crop.getScaledInstance(w, h, java.awt.Image.SCALE_AREA_AVERAGING), 0, 0, null); }
                finally { small.dispose(); }
            }
        } finally { g.dispose(); }
        atlas = Pixels.from(sheet);
    }

    private static String sha(byte[] data) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)); }
        catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }
}
