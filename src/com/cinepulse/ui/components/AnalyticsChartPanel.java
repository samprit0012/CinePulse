package com.cinepulse.ui.components;

import com.cinepulse.ui.CinePulseTheme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;

public class AnalyticsChartPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private String chartTitle;
    private Map<String, Integer> data = new LinkedHashMap<>();

    public AnalyticsChartPanel(String chartTitle) {
        this.chartTitle = chartTitle;
        setOpaque(false);
        setPreferredSize(new Dimension(520, 260));
    }

    public void setChartData(String title, Map<String, Integer> newData) {
        this.chartTitle = title;
        this.data = new LinkedHashMap<>(newData);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        g2.setColor(CinePulseTheme.BG_CARD);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
        g2.setColor(CinePulseTheme.BORDER_SUBTLE);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

        g2.setColor(CinePulseTheme.TEXT_PRIMARY);
        g2.setFont(CinePulseTheme.FONT_SUBTITLE);
        g2.drawString(chartTitle, 18, 28);

        if (data.isEmpty()) {
            g2.setColor(CinePulseTheme.TEXT_SECONDARY);
            g2.drawString("No analytics data available.", 18, 60);
            g2.dispose();
            return;
        }

        int maxVal = 1;
        for (int v : data.values()) {
            if (v > maxVal) {
                maxVal = v;
            }
        }

        int leftPad = 125;
        int rightPad = 56;
        int topPad = 48;
        int bottomPad = 20;
        int availableHeight = Math.max(40, h - topPad - bottomPad);
        int rowHeight = availableHeight / data.size();
        int barHeight = Math.max(14, Math.min(28, rowHeight - 10));
        int maxBarWidth = Math.max(40, w - leftPad - rightPad);

        Color[] palette = {
                CinePulseTheme.ACCENT_CRIMSON,
                CinePulseTheme.ACCENT_TEAL,
                CinePulseTheme.ACCENT_VIOLET,
                CinePulseTheme.ACCENT_GOLD,
                CinePulseTheme.ACCENT_BLUE
        };

        int idx = 0;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            int y = topPad + (idx * rowHeight);
            int barWidth = (int) Math.round(((double) entry.getValue() / maxVal) * maxBarWidth);

            g2.setColor(CinePulseTheme.TEXT_SECONDARY);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString(entry.getKey(), 18, y + (barHeight / 2) + 5);

            g2.setColor(CinePulseTheme.BG_INPUT);
            g2.fillRoundRect(leftPad, y, maxBarWidth, barHeight, 8, 8);

            Color c = palette[idx % palette.length];
            GradientPaint gp = new GradientPaint(leftPad, y, c, leftPad + Math.max(10, barWidth), y, c.brighter());
            g2.setPaint(gp);
            g2.fillRoundRect(leftPad, y, Math.max(6, barWidth), barHeight, 8, 8);

            g2.setColor(CinePulseTheme.TEXT_PRIMARY);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString(String.valueOf(entry.getValue()), leftPad + maxBarWidth + 10, y + (barHeight / 2) + 5);
            idx++;
        }
        g2.dispose();
    }
}
