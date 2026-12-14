import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Play Store exports using the existing brand geometry and bundled fonts. */
public final class GeneratePlayStoreAssets {
    static final int SS = 3;
    static Font font(Path root, String file, float size) throws Exception {
        return Font.createFont(Font.TRUETYPE_FONT, root.resolve(
            "shared/src/commonMain/composeResources/font/" + file).toFile()).deriveFont(size);
    }
    static Graphics2D graphics(BufferedImage image) {
        Graphics2D g = image.createGraphics();
        g.scale(SS, SS);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }
    static void mark(Graphics2D g, double cx, double cy, double size) {
        AffineTransform transform = g.getTransform();
        g.translate(cx - size / 2, cy - size / 2);
        GenerateAppIcons.draw(g, (int) size, false);
        g.setTransform(transform);
    }
    static void save(BufferedImage hi, int width, int height, Path path) throws Exception {
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(hi, 0, 0, width, height, null);
        g.dispose();
        ImageIO.write(out, "png", path.toFile());
        System.out.println(path + " | " + width + " x " + height + " | " + Files.size(path) + " bytes");
    }
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args.length > 0 ? args[0] : ".").toAbsolutePath().normalize();
        Path output = root.resolve("brand/play-store");
        Files.createDirectories(output);
        BufferedImage icon = new BufferedImage(512 * SS, 512 * SS, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = graphics(icon);
        g.setColor(GenerateAppIcons.ESPRESSO); g.fillRect(0, 0, 512, 512);
        mark(g, 256, 256, 512); g.dispose();
        save(icon, 512, 512, output.resolve("app-icon-512.png"));

        BufferedImage banner = new BufferedImage(1024 * SS, 500 * SS, BufferedImage.TYPE_INT_RGB);
        g = graphics(banner);
        g.setColor(GenerateAppIcons.ESPRESSO); g.fillRect(0, 0, 1024, 500);
        g.setColor(new Color(0x422A26));
        g.setStroke(new BasicStroke(1));
        g.draw(new Ellipse2D.Double(657, 100, 300, 300));
        g.draw(new Ellipse2D.Double(637, 80, 340, 340));
        mark(g, 807, 250, 310);

        g.setColor(GenerateAppIcons.ROSE);
        g.setFont(font(root, "plus_jakarta_sans_semibold.ttf", 16));
        g.drawString("YOUR PERSONAL COFFEE JOURNAL", 64, 100);
        g.setColor(GenerateAppIcons.PAPER);
        g.setFont(font(root, "libre_caslon_text_semibold.ttf", 64));
        g.drawString("CoffeeXp", 60, 190);
        g.setFont(font(root, "libre_caslon_text_semibold.ttf", 39));
        g.drawString("Every cup tells", 64, 276);
        g.drawString("a story.", 64, 326);
        g.setColor(GenerateAppIcons.ROSE);
        g.fillRect(64, 363, 42, 3);
        g.setFont(font(root, "plus_jakarta_sans_regular.ttf", 18));
        g.drawString("Log your brews. Remember your favorites.", 64, 407);
        g.dispose();
        save(banner, 1024, 500, output.resolve("feature-graphic-en-1024x500.png"));
    }
}
