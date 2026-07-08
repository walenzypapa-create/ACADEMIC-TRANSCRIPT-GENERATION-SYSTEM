package transcriptsystem.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

/** Generates small, colourful circular icons on the fly using Java2D — no bundled image assets. */
public final class IconFactory {

    private IconFactory() {
    }

    public static ImageIcon coloredDot(Color color, String glyph) {
        int size = 22;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint gradient = new GradientPaint(0, 0, color.brighter(), size, size, color.darker());
        g2.setPaint(gradient);
        g2.fill(new Ellipse2D.Float(1, 1, size - 2, size - 2));

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int tx = (size - fm.stringWidth(glyph)) / 2;
        int ty = (size - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(glyph, tx, ty);

        g2.dispose();
        return new ImageIcon(img);
    }
}
