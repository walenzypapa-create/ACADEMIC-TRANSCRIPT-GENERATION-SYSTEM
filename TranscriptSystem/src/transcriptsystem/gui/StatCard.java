package transcriptsystem.gui;

import javax.swing.*;
import java.awt.*;

/** A rounded, gradient-filled "stat card" used on the dashboard. Pure Java2D — no image assets. */
public class StatCard extends JPanel {

    private String title;
    private String value;
    private final Color baseColor;

    public StatCard(String title, String value, Color baseColor) {
        this.title = title;
        this.value = value;
        this.baseColor = baseColor;
        setOpaque(false);
        setPreferredSize(new Dimension(210, 120));
    }

    public void updateValue(String newValue) {
        this.value = newValue;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        GradientPaint gradient = new GradientPaint(0, 0, baseColor.brighter(), 0, h, baseColor.darker());
        g2.setPaint(gradient);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 22, 22);

        g2.setColor(baseColor.darker().darker());
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, 22, 22);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        g2.drawString(title.toUpperCase(), 16, 26);

        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        g2.drawString(value, 16, h - 22);

        g2.dispose();
    }
}
