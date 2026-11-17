package ui;

import javax.swing.JPanel;
import java.awt.*;
import java.util.Map;
import java.util.TreeMap;

/** Draws positive and negative profits on opposite sides of the zero line. */
final class ProfitChart extends JPanel {
    private final Map<String, Double> totals;

    ProfitChart(Map<String, Double> totals) {
        this.totals = new TreeMap<>(totals);
        setBackground(Theme.PAPER);
        setPreferredSize(new Dimension(Theme.CHART_MIN_WIDTH, Math.max(Theme.CHART_ROW * 3, Theme.CHART_ROW * (totals.size() + 1))));
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Theme.COFFEE);
        if (totals.isEmpty()) {
            g.drawString("No harvests to chart.", Theme.LARGE, Theme.PAGE + Theme.XS);
            g.dispose();
            return;
        }

        double scale = totals.values().stream().mapToDouble(Math::abs).max().orElse(1);
        if (scale == 0) scale = 1;
        int zero = getWidth() / 2;
        int span = Math.max(1, zero - Theme.PAGE);
        g.drawString("Zero profit", zero - Theme.PAGE - Theme.SMALL, Theme.SECTION);
        g.drawLine(zero, Theme.PAGE + Theme.XS, zero, getHeight() - Theme.SMALL);
        int y = Theme.PAGE + Theme.MEDIUM;
        for (var entry : totals.entrySet()) {
            double value = entry.getValue();
            int pixels = (int) Math.round(Math.abs(value) * span / scale);
            String label = entry.getKey() + "   " + MainWindow.money(value);
            g.setColor(Theme.COFFEE);
            g.drawString(label, Theme.LARGE, y + Theme.MEDIUM);
            g.setColor(value < 0 ? Theme.BRICK : Theme.GREEN);
            g.fillRect(value < 0 ? zero - pixels : zero, y + Theme.LARGE + Theme.XS, pixels, Theme.LARGE);
            y += Theme.CHART_ROW;
        }
        g.dispose();
    }
}

