package transcriptsystem.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.util.LinkedHashMap;
import java.util.Map;

/** Colourful Java2D pie chart showing how many students fall into each classification band. */
public class PieChartPanel extends JPanel {

    private Map<String, Integer> data = new LinkedHashMap<>();

    private static final Color[] PALETTE = {
            new Color(46, 204, 113), new Color(52, 152, 219), new Color(241, 196, 15),
            new Color(230, 126, 34), new Color(231, 76, 60), new Color(155, 89, 182)
    };

    public PieChartPanel() {
        setPreferredSize(new Dimension(360, 260));
        setOpaque(false);
    }

    public void setData(Map<String, Integer> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int total = data.values().stream().mapToInt(Integer::intValue).sum();
        int diameter = Math.min(getHeight() - 20, 220);
        int x = 20, y = 20;

        if (total == 0) {
            g2.setColor(Color.GRAY);
            g2.drawString("No graded students yet.", x, y + 20);
            g2.dispose();
            return;
        }

        double startAngle = 0;
        int colorIndex = 0;
        int legendY = 20;
        int legendX = x + diameter + 30;

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            double angle = 360.0 * entry.getValue() / total;
            Color color = PALETTE[colorIndex % PALETTE.length];

            g2.setColor(color);
            g2.fill(new Arc2D.Double(x, y, diameter, diameter, startAngle, angle, Arc2D.PIE));

            g2.setColor(color);
            g2.fillRoundRect(legendX, legendY, 14, 14, 4, 4);
            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            g2.drawString(entry.getKey() + " (" + entry.getValue() + ")", legendX + 20, legendY + 12);

            startAngle += angle;
            colorIndex++;
            legendY += 24;
        }

        g2.dispose();
    }
}
