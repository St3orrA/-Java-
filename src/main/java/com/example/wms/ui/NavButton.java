package com.example.wms.ui;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 左侧导航按钮。使用自定义绘制实现更接近桌面管理软件的选中与悬停效果。
 */
public class NavButton extends JButton {

    private final String iconName;
    private final Font normalFont;
    private final Font selectedFont;
    private boolean active;
    private boolean hovering;

    public NavButton(String text, String iconName) {
        super(text);
        this.iconName = iconName;
        this.normalFont = Theme.font(Font.PLAIN, 14);
        this.selectedFont = Theme.font(Font.BOLD, 14);

        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setHorizontalAlignment(LEFT);
        setPreferredSize(new Dimension(180, 46));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        setAlignmentX(LEFT_ALIGNMENT);
        setFont(normalFont);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovering = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovering = false;
                repaint();
            }
        });
    }

    @Override
    public void setSelected(boolean selected) {
        super.setSelected(selected);
        this.active = selected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            if (active) {
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, width - 1, height - 1, 12, 12);
            } else if (hovering) {
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRoundRect(0, 0, width - 1, height - 1, 12, 12);
            }

            Color foreground = active ? Color.WHITE : (hovering ? new Color(226, 238, 252) : Theme.NAV_TEXT);
            g2.setColor(foreground);
            AppIcons.paint(g2, iconName, 18, (height - 18) / 2, 18, foreground);

            g2.setFont(active ? selectedFont : normalFont);
            FontMetrics fm = g2.getFontMetrics();
            int textX = 48;
            int textY = (height - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), textX, textY);
        } finally {
            g2.dispose();
        }
    }
}
