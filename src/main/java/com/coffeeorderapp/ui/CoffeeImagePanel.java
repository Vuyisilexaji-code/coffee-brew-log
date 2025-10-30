package com.coffeeorderapp.ui;

import javax.swing.*;
import java.awt.*;

/**
 * A tiny custom-painted panel that draws a simple coffee cup with steam.
 * This avoids needing an external image file and keeps the project beginner-friendly.
 */
public class CoffeeImagePanel extends JPanel {
    public CoffeeImagePanel() {
        // Give it a light background to resemble a café header
        setBackground(new Color(250, 245, 240));
        setOpaque(true);
    }

    // Suggest a nice header size
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(600, 120);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            int w = getWidth();
            int h = getHeight();

            // Smooth edges
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Subtle top-to-bottom gradient background
            GradientPaint gp = new GradientPaint(0, 0, new Color(255, 252, 248), 0, h,
                    new Color(241, 233, 223));
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);

            // Draw a simple coffee cup in the left area
            int cupWidth = 120;
            int cupHeight = 60;
            int cupX = 30;
            int cupY = h / 2 - cupHeight / 2;

            // Cup body
            g2.setColor(new Color(245, 245, 245));
            g2.fillRoundRect(cupX, cupY, cupWidth, cupHeight, 20, 20);
            g2.setColor(new Color(180, 180, 180));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(cupX, cupY, cupWidth, cupHeight, 20, 20);

            // Cup handle (a simple oval/arc on the right of the cup)
            int handleX = cupX + cupWidth - 10;
            int handleY = cupY + 10;
            int handleW = 26;
            int handleH = cupHeight - 20;
            g2.setColor(new Color(245, 245, 245));
            g2.fillOval(handleX, handleY, handleW, handleH);
            g2.setColor(new Color(180, 180, 180));
            g2.drawOval(handleX, handleY, handleW, handleH);

            // Coffee liquid (top)
            g2.setColor(new Color(111, 78, 55)); // coffee brown
            g2.fillRoundRect(cupX + 6, cupY + 6, cupWidth - 12, 16, 10, 10);

            // Saucer
            int saucerW = cupWidth + 40;
            int saucerH = 18;
            int saucerX = cupX - 20;
            int saucerY = cupY + cupHeight - 4;
            g2.setColor(new Color(235, 235, 235));
            g2.fillOval(saucerX, saucerY, saucerW, saucerH);
            g2.setColor(new Color(180, 180, 180));
            g2.drawOval(saucerX, saucerY, saucerW, saucerH);

            // Steam lines above coffee
            g2.setColor(new Color(160, 160, 160));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int steamBaseX = cupX + cupWidth / 2;
            for (int i = -1; i <= 1; i++) {
                int sx = steamBaseX + i * 12;
                int sy = cupY - 6;
                // Draw a wavy-like path using quadratic curves
                drawSteam(g2, sx, sy);
            }

            // Title text on the right side
            g2.setColor(new Color(80, 60, 40));
            Font base = getFont() != null ? getFont() : new Font("SansSerif", Font.BOLD, 18);
            Font title = base.deriveFont(Font.BOLD, 22f);
            g2.setFont(title);
            String t1 = "Coffee Order App";
            FontMetrics fm = g2.getFontMetrics();
            int textX = cupX + cupWidth + 40;
            int textY = cupY + fm.getAscent();
            g2.drawString(t1, textX, textY);

            g2.setFont(base.deriveFont(Font.PLAIN, 13f));
            g2.setColor(new Color(99, 85, 72));
            g2.drawString("Fresh • Warm • Delicious", textX, textY + 24);
        } finally {
            g2.dispose();
        }
    }

    private void drawSteam(Graphics2D g2, int x, int y) {
        // A simple bezier-like steam using 3 arcs
        int h = 28;
        int w = 10;
        for (int i = 0; i < 3; i++) {
            int yy = y - i * h;
            g2.drawArc(x - w, yy - h, w * 2, h * 2, 0, 60);
        }
    }
}
