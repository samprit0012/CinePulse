package com.cinepulse.ui.components;

import com.cinepulse.ui.CinePulseTheme;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class RoundedPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final int cornerRadius;
    private Color fillColor;
    private Color strokeColor;

    public RoundedPanel(int cornerRadius, Color fillColor, LayoutManager layout) {
        super(layout);
        this.cornerRadius = cornerRadius;
        this.fillColor = fillColor;
        this.strokeColor = CinePulseTheme.BORDER_SUBTLE;
        setOpaque(false);
    }

    public RoundedPanel(int cornerRadius, Color fillColor) {
        this(cornerRadius, fillColor, null);
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fillColor);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
        g2.setColor(strokeColor);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
        g2.dispose();
        super.paintComponent(g);
    }
}
