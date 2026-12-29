package com.example.wms.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * 用 Java2D 绘制的轻量图标，避免依赖外部图片资源。
 */
public final class AppIcons {

    private AppIcons() {
    }

    public static void paint(Graphics2D g2, String name, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) g2.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.setColor(color);
            g.setStroke(new BasicStroke(Math.max(1.7f, size * 0.085f),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double s = size;
            switch (name) {
                case "inbound":
                    paintInbound(g, x, y, s);
                    break;
                case "outbound":
                    paintOutbound(g, x, y, s);
                    break;
                case "inventory":
                    paintInventory(g, x, y, s);
                    break;
                case "logout":
                    paintLogout(g, x, y, s);
                    break;
                case "box":
                default:
                    paintBox(g, x, y, s);
                    break;
            }
        } finally {
            g.dispose();
        }
    }

    private static void paintBox(Graphics2D g, int x, int y, double s) {
        Path2D box = new Path2D.Double();
        box.moveTo(x + 0.18 * s, y + 0.32 * s);
        box.lineTo(x + 0.50 * s, y + 0.16 * s);
        box.lineTo(x + 0.82 * s, y + 0.32 * s);
        box.lineTo(x + 0.82 * s, y + 0.72 * s);
        box.lineTo(x + 0.50 * s, y + 0.88 * s);
        box.lineTo(x + 0.18 * s, y + 0.72 * s);
        box.closePath();
        g.draw(box);
        g.draw(new Line2D.Double(x + 0.18 * s, y + 0.32 * s, x + 0.50 * s, y + 0.48 * s));
        g.draw(new Line2D.Double(x + 0.82 * s, y + 0.32 * s, x + 0.50 * s, y + 0.48 * s));
        g.draw(new Line2D.Double(x + 0.50 * s, y + 0.16 * s, x + 0.50 * s, y + 0.48 * s));
        g.draw(new Line2D.Double(x + 0.50 * s, y + 0.48 * s, x + 0.50 * s, y + 0.88 * s));
    }

    private static void paintTray(Graphics2D g, int x, int y, double s) {
        g.draw(new Line2D.Double(x + 0.16 * s, y + 0.60 * s, x + 0.16 * s, y + 0.84 * s));
        g.draw(new Line2D.Double(x + 0.16 * s, y + 0.84 * s, x + 0.84 * s, y + 0.84 * s));
        g.draw(new Line2D.Double(x + 0.84 * s, y + 0.84 * s, x + 0.84 * s, y + 0.60 * s));
    }

    private static void paintInbound(Graphics2D g, int x, int y, double s) {
        paintTray(g, x, y, s);
        g.draw(new Line2D.Double(x + 0.50 * s, y + 0.12 * s, x + 0.50 * s, y + 0.66 * s));
        g.draw(new Line2D.Double(x + 0.50 * s, y + 0.66 * s, x + 0.34 * s, y + 0.50 * s));
        g.draw(new Line2D.Double(x + 0.50 * s, y + 0.66 * s, x + 0.66 * s, y + 0.50 * s));
    }

    private static void paintOutbound(Graphics2D g, int x, int y, double s) {
        paintTray(g, x, y, s);
        g.draw(new Line2D.Double(x + 0.50 * s, y + 0.70 * s, x + 0.50 * s, y + 0.16 * s));
        g.draw(new Line2D.Double(x + 0.50 * s, y + 0.16 * s, x + 0.34 * s, y + 0.32 * s));
        g.draw(new Line2D.Double(x + 0.50 * s, y + 0.16 * s, x + 0.66 * s, y + 0.32 * s));
    }

    private static void paintInventory(Graphics2D g, int x, int y, double s) {
        double box = 0.25 * s;
        double arc = 0.06 * s;
        g.draw(new RoundRectangle2D.Double(x + 0.16 * s, y + 0.16 * s, box, box, arc, arc));
        g.draw(new RoundRectangle2D.Double(x + 0.59 * s, y + 0.16 * s, box, box, arc, arc));
        g.draw(new RoundRectangle2D.Double(x + 0.16 * s, y + 0.59 * s, box, box, arc, arc));
        g.draw(new RoundRectangle2D.Double(x + 0.59 * s, y + 0.59 * s, box, box, arc, arc));
    }

    private static void paintLogout(Graphics2D g, int x, int y, double s) {
        g.draw(new RoundRectangle2D.Double(x + 0.14 * s, y + 0.14 * s, 0.38 * s, 0.72 * s, 0.06 * s, 0.06 * s));
        g.draw(new Line2D.Double(x + 0.38 * s, y + 0.50 * s, x + 0.86 * s, y + 0.50 * s));
        g.draw(new Line2D.Double(x + 0.86 * s, y + 0.50 * s, x + 0.70 * s, y + 0.34 * s));
        g.draw(new Line2D.Double(x + 0.86 * s, y + 0.50 * s, x + 0.70 * s, y + 0.66 * s));
    }

    /**
     * 绘制应用品牌标志：蓝色渐变圆角方块 + 白色包裹图标。
     */
    public static void paintBrand(Graphics2D g2, int x, int y, int size) {
        Graphics2D g = (Graphics2D) g2.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            int arc = (int) Math.round(size * 0.28);
            g.setColor(new Color(15, 23, 42, 45));
            g.fillRoundRect(x + 1, y + 3, size - 2, size - 2, arc, arc);
            g.setPaint(new GradientPaint(
                    x, y, new Color(96, 165, 250),
                    x + size, y + size, new Color(37, 99, 235)));
            g.fillRoundRect(x, y, size, size, arc, arc);
            g.setColor(new Color(255, 255, 255, 32));
            g.fillRoundRect(x + 2, y + 2, size - 4, (int) (size * 0.42), arc, arc);
            paint(g, "box", x + (int) (size * 0.24), y + (int) (size * 0.22),
                    (int) (size * 0.54), Color.WHITE);
        } finally {
            g.dispose();
        }
    }

    public static Image createWindowIcon() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            paintBrand(g, 2, 1, 60);
        } finally {
            g.dispose();
        }
        return image;
    }
}
