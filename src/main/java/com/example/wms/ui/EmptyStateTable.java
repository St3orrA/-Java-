package com.example.wms.ui;

import javax.swing.JTable;
import javax.swing.table.TableModel;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 数据为空时在表格中央显示提示文字的 JTable。
 */
public class EmptyStateTable extends JTable {

    private final String emptyText;

    public EmptyStateTable(TableModel model, String emptyText) {
        super(model);
        this.emptyText = emptyText;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() > 0 || emptyText == null || emptyText.isEmpty()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(Theme.font(Font.PLAIN, 14));
            g2.setColor(Theme.MUTED_LIGHT);
            FontMetrics fm = g2.getFontMetrics();
            int x = Math.max(8, (getWidth() - fm.stringWidth(emptyText)) / 2);
            int y = Math.max(fm.getHeight(), (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.drawString(emptyText, x, y);
        } finally {
            g2.dispose();
        }
    }
}
