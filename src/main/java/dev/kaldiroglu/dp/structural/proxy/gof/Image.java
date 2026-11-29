package dev.kaldiroglu.dp.structural.proxy.gof;

import java.util.Map;

/**
 * RealSubject role of the Proxy solution (GoF, Participants, p. 210).
 *
 * <p>The actual raster image. Constructing it is <em>expensive</em> because the
 * whole pixel buffer has to be read from disk, so we want to defer creating it
 * until the image really must be drawn. That deferral is exactly what
 * {@link ImageProxy} provides.</p>
 */
public class Image implements Graphic {

    /**
     * Stands in for the image files on disk: the width and height in each file's header.
     * The document stores the same extent in its {@link ImageProxy}, so the page is drawn at
     * the size it was laid out with.
     */
    private static final Map<String, Extent> FILES_ON_DISK = Map.of(
            "diagram.png", new Extent(800, 600),
            "photo.png", new Extent(1024, 768),
            "map.png", new Extent(210, 297));

    private final String fileName;
    private Extent extent;

    public Image(String fileName) {
        this.fileName = fileName;
        load(); // expensive: reads the whole raster from disk up front
    }

    @Override
    public void load() {
        System.out.println("[Image] Loading raster data from '" + fileName + "' (expensive)...");
        // A real implementation would parse the image header and pixel data here;
        // the extent is discovered while reading the file.
        this.extent = readExtentFromFile();
    }

    private Extent readExtentFromFile() {
        Extent header = FILES_ON_DISK.get(fileName);
        if (header == null) {
            throw new IllegalArgumentException("no such image file: " + fileName);
        }
        return header;
    }

    @Override
    public void draw(Point at) {
        System.out.println("[Image] Drawing '" + fileName + "' " + extent + " at " + at);
    }

    @Override
    public Extent getExtent() {
        return extent;
    }

    @Override
    public void store() {
        System.out.println("[Image] Storing raster data of '" + fileName + "'");
    }

    public String fileName() {
        return fileName;
    }
}
