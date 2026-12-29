package com.example.wms.ui;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * 带圆角、浅色边框的白色卡片容器。
 */
public class CardPanel extends JPanel {

    public CardPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            int arc = 16;
            g2.setColor(Theme.CARD);
            g2.fillRoundRect(0, 0, width - 1, height - 1, arc, arc);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, width - 1, height - 1, arc, arc);
        } finally {
            g2.dispose();
        }
    }
}
