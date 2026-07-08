package transcriptsystem.gui;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Colourful Java2D bar chart comparing average CGPA across programmes. */
public class BarChartPanel extends JPanel {

    private Map<String, Double> data = new LinkedHashMap<>();

    private static final Color[] PALETTE = {
            new Color(52, 152, 219), new Color(46, 204, 113), new Color(155, 89, 182),
            new Color(230, 126, 34), new Color(26, 188, 156), new Color(231, 76, 60)
    };

    public BarChartPanel() {
        setPreferredSize(new Dimension(500, 260));
        setOpaque(false);
    }

    public void setData(Map<String, Double> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth(), height = getHeight();
        int marginBottom = 50, marginTop = 20, marginLeft = 10;
        int chartHeight = height - marginBottom - marginTop;

        if (data.isEmpty()) {
            g2.setColor(Color.GRAY);
            g2.drawString("No programme data yet.", marginLeft, marginTop + 20);
            g2.dispose();
            return;
        }

        int n = data.size();
        int gap = 24;
        int barWidth = Math.max(30, (width - marginLeft - gap * (n + 1)) / n);

        g2.setColor(new Color(200, 200, 200));
        g2.drawLine(marginLeft, marginTop + chartHeight, width - 10, marginTop + chartHeight);

        // Scale is CGPA out of 4.0 rather than 100
        int x = marginLeft + gap;
        int colorIndex = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            double cgpa = entry.getValue();
            int barHeight = (int) (chartHeight * Math.min(cgpa, 4.0) / 4.0);
            int barY = marginTop + chartHeight - barHeight;

            Color color = PALETTE[colorIndex % PALETTE.length];
            GradientPaint gp = new GradientPaint(x, barY, color.brighter(), x, barY + barHeight, color.darker());
            g2.setPaint(gp);
            g2.fillRoundRect(x, barY, barWidth, barHeight, 10, 10);

            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            String label = String.format("%.2f", cgpa);
            g2.drawString(label, x + barWidth / 2 - 12, barY - 6);

            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            String name = entry.getKey();
            if (name.length() > 12) name = name.substring(0, 11) + "…";
            g2.drawString(name, x, marginTop + chartHeight + 18);

            x += barWidth + gap;
            colorIndex++;
        }

        g2.dispose();
    }
}
