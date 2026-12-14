import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Marketing frames around unmodified, real emulator captures. */
public final class GeneratePlayStoreScreenshots {
    public static void main(String[] args) throws Exception {
        Path root = Path.of(".").toAbsolutePath().normalize();
        String profile = args.length > 0 ? args[0] : "screenshots";
        if (!java.util.List.of("screenshots", "tablet-7", "tablet-10").contains(profile))
            throw new IllegalArgumentException("Unknown capture profile");
        boolean tablet = !profile.equals("screenshots");
        Path out = root.resolve("brand/play-store/" + profile);
        String[] names = {"01-journal", "02-brew", "03-tasting", "04-coffee"};
        String[][] titles = {{"Your coffee.", "Your story."}, {"Keep the recipe.", "Repeat the joy."}, {"Remember every", "tasting note."}, {"Get to know", "your coffee."}};
        String[] subtitles = {"A personal journal for every coffee you try.", "Save the details behind your favorite brews.", "Capture the flavors that make each cup yours.", "From origin and roaster to roast date."};
        BufferedImage preview = new BufferedImage(1440, 640, BufferedImage.TYPE_INT_RGB);
        Graphics2D pg = preview.createGraphics();
        pg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        for (int i=0; i<4; i++) {
            boolean dark = i%2==0;
            Color bg = dark ? GenerateAppIcons.ESPRESSO : GenerateAppIcons.PAPER;
            Color fg = dark ? GenerateAppIcons.PAPER : GenerateAppIcons.ESPRESSO;
            BufferedImage art = new BufferedImage(1440,2560,BufferedImage.TYPE_INT_RGB);
            Graphics2D g = art.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setColor(bg); g.fillRect(0,0,1440,2560);
            g.setColor(dark ? GenerateAppIcons.ROSE : new Color(0x6F5A52));
            g.setFont(GeneratePlayStoreAssets.font(root,"plus_jakarta_sans_semibold.ttf",24));
            g.drawString("COFFEEXP  /  YOUR PERSONAL COFFEE JOURNAL",100,83);
            g.setColor(fg);
            g.setFont(GeneratePlayStoreAssets.font(root,"libre_caslon_text_semibold.ttf",88));
            g.drawString(titles[i][0],96,207);
            g.drawString(titles[i][1],96,313);
            g.setColor(dark ? GenerateAppIcons.ROSE : new Color(0x6F5A52));
            g.setFont(GeneratePlayStoreAssets.font(root,"plus_jakarta_sans_regular.ttf",30));
            g.drawString(subtitles[i],100,392);
            BufferedImage raw = ImageIO.read(out.resolve("raw/"+names[i]+".png").toFile());
            int expectedWidth = profile.equals("tablet-7") ? 1200 : profile.equals("tablet-10") ? 1600 : 1080;
            int expectedHeight = profile.equals("tablet-7") ? 1920 : profile.equals("tablet-10") ? 2560 : 2400;
            if(raw.getWidth()!=expectedWidth || raw.getHeight()!=expectedHeight) throw new IllegalStateException("Unexpected capture dimensions");
            int x=tablet?120:270,y=tablet?500:468,w=tablet?1200:900,h=tablet?1920:2000;
            g.setColor(dark ? new Color(0x64453E) : new Color(0xD3C3C0));
            g.fill(new RoundRectangle2D.Double(x-10,y-10,w+20,h+20,52,52));
            Shape old = g.getClip();
            g.clip(new RoundRectangle2D.Double(x,y,w,h,36,36));
            g.drawImage(raw,x,y,w,h,null); g.setClip(old);
            g.dispose();
            Path file=out.resolve(names[i]+"-1440x2560.png");
            ImageIO.write(art,"png",file.toFile());
            if(Files.size(file)>8*1024*1024) throw new IllegalStateException("Image exceeds upload size limit");
            System.out.println(file+" | 1440 x 2560 | "+Files.size(file)+" bytes");
            pg.drawImage(art,i*360,0,360,640,null);
        }
        pg.dispose();
        ImageIO.write(preview,"png",out.resolve("preview.png").toFile());
    }
}
