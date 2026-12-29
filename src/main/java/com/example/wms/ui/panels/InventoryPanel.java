package com.example.wms.ui.panels;

import com.example.wms.entity.InventoryItem;
import com.example.wms.service.InventoryService;
import com.example.wms.ui.CardPanel;
import com.example.wms.ui.EmptyStateTable;
import com.example.wms.ui.Theme;
import com.example.wms.ui.Ui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * 库存查询界面。
 */
public class InventoryPanel extends JPanel {

    private final InventoryService service = new InventoryService();
    private final JTextField searchField = Ui.searchField("输入货物编号 / 名称 / 库位");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"货物编号", "货物名称", "库位", "库存数量", "单位", "更新时间"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new EmptyStateTable(tableModel, "暂无库存，完成入库后会显示在这里");
    private final JLabel footerLabel = new JLabel("共 0 条记录");
    private List<InventoryItem> inventoryList = new ArrayList<>();

    public InventoryPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);

        add(Ui.pageHeader("库存管理",
                "按货物和库位查询当前库存；库存数量只由入库、出库自动维护，不支持手工修改。"),
                BorderLayout.NORTH);

        Ui.styleTable(table);
        Ui.setColumnWidths(table, 110, 160, 100, 90, 60, 170);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane scrollPane = Ui.scrollPane(table);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.setOpaque(false);
        searchRow.setBorder(new EmptyBorder(0, 0, 12, 0));
        JButton queryButton = Ui.primaryButton("查询");
        JButton resetButton = Ui.secondaryButton("重置");
        queryButton.addActionListener(e -> refreshData());
        resetButton.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        searchField.addActionListener(e -> refreshData());
        searchRow.add(searchField);
        searchRow.add(queryButton);
        searchRow.add(resetButton);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(10, 2, 0, 2));
        footerLabel.setFont(Theme.font(Font.PLAIN, 12));
        footerLabel.setForeground(Theme.MUTED);
        JLabel tipLabel = new JLabel("库存随入库 / 出库自动变化");
        tipLabel.setFont(Theme.font(Font.PLAIN, 12));
        tipLabel.setForeground(Theme.MUTED_LIGHT);
        footerPanel.add(footerLabel, BorderLayout.WEST);
        footerPanel.add(tipLabel, BorderLayout.EAST);

        CardPanel card = new CardPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 12, 18));
        card.add(searchRow, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(footerPanel, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            inventoryList = service.list(searchField.getText());
            tableModel.setRowCount(0);
            for (InventoryItem item : inventoryList) {
                tableModel.addRow(new Object[]{
                        item.getGoodsNo(),
                        item.getName(),
                        item.getLocation(),
                        item.getQuantity(),
                        item.getUnit(),
                        Ui.formatDateTime(item.getUpdatedAt())
                });
            }
            footerLabel.setText("共 " + inventoryList.size() + " 条库存记录");
            table.clearSelection();
        } catch (RuntimeException ex) {
            inventoryList = new ArrayList<>();
            tableModel.setRowCount(0);
            footerLabel.setText("加载失败");
            Ui.showError(this, "查询库存失败：" + messageOf(ex));
        }
    }

    private String messageOf(RuntimeException ex) {
        return ex.getMessage() == null || ex.getMessage().isEmpty() ? "操作失败，请稍后重试。" : ex.getMessage();
    }
}
