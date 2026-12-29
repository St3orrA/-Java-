package com.example.wms.ui.panels;

import com.example.wms.entity.Goods;
import com.example.wms.service.GoodsService;
import com.example.wms.ui.CardPanel;
import com.example.wms.ui.EmptyStateTable;
import com.example.wms.ui.Theme;
import com.example.wms.ui.Ui;
import com.example.wms.ui.dialogs.GoodsDialog;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * 货物信息管理界面。
 */
public class GoodsPanel extends JPanel {

    private final GoodsService service = new GoodsService();
    private final JTextField searchField = Ui.searchField("输入货物编号 / 名称 / 类型 / 货主");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"货物编号", "名称", "类型", "规格", "单位", "重量(kg)", "货主", "当前库存", "备注"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new EmptyStateTable(tableModel, "暂无货物，点击右上角“新增货物”开始登记");
    private final JLabel footerLabel = new JLabel("共 0 条记录");
    private final JButton editButton = Ui.secondaryButton("编辑");
    private final JButton deleteButton = Ui.dangerButton("删除");
    private List<Goods> goodsList = new ArrayList<>();

    public GoodsPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);

        JButton addButton = Ui.primaryButton("新增货物");
        addButton.addActionListener(e -> openAddDialog());

        JPanel header = Ui.pageHeader("货物信息管理",
                "维护货物基础档案，查看每种货物的当前库存；已有库存或出入库记录的货物不能删除。",
                addButton, editButton, deleteButton);
        add(header, BorderLayout.NORTH);

        Ui.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        Ui.setColumnWidths(table, 120, 155, 80, 130, 55, 85, 110, 85, 175);
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);

        editButton.addActionListener(e -> openEditDialog());
        deleteButton.addActionListener(e -> deleteSelected());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectionButtons();
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    openEditDialog();
                }
            }
        });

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
        JLabel tipLabel = new JLabel("双击行可快速编辑");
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

    /**
     * 窗口打开后将焦点放在查询框，避免默认聚焦在“退出登录”上。
     */
    public void requestInitialFocus() {
        searchField.requestFocusInWindow();
    }

    public void refreshData() {
        try {
            goodsList = service.list(searchField.getText());
            tableModel.setRowCount(0);
            for (Goods goods : goodsList) {
                tableModel.addRow(new Object[]{
                        goods.getGoodsNo(),
                        goods.getName(),
                        goods.getCategory(),
                        goods.getSpec(),
                        goods.getUnit(),
                        goods.getWeight(),
                        goods.getOwner(),
                        goods.getStock(),
                        goods.getRemark()
                });
            }
            footerLabel.setText("共 " + goodsList.size() + " 条记录");
            table.clearSelection();
            updateSelectionButtons();
        } catch (RuntimeException ex) {
            goodsList = new ArrayList<>();
            tableModel.setRowCount(0);
            footerLabel.setText("加载失败");
            updateSelectionButtons();
            Ui.showError(this, "查询货物信息失败：" + messageOf(ex));
        }
    }

    private void openAddDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        GoodsDialog dialog = new GoodsDialog(owner, service, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
            Ui.showInfo(this, "货物新增成功。");
        }
    }

    private void openEditDialog() {
        Goods selected = selectedGoods();
        if (selected == null) {
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(this);
        GoodsDialog dialog = new GoodsDialog(owner, service, selected);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
            Ui.showInfo(this, "货物修改已保存。");
        }
    }

    private void deleteSelected() {
        Goods selected = selectedGoods();
        if (selected == null) {
            return;
        }
        boolean confirmed = Ui.confirm(this,
                "确定删除货物【" + selected.getGoodsNo() + " " + selected.getName() + "】吗？\n删除后不可恢复。",
                "确认删除");
        if (!confirmed) {
            return;
        }
        try {
            service.delete(selected.getId());
            refreshData();
            Ui.showInfo(this, "货物已删除。");
        } catch (RuntimeException ex) {
            Ui.showError(this, messageOf(ex));
        }
    }

    private Goods selectedGoods() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= goodsList.size()) {
            return null;
        }
        return goodsList.get(row);
    }

    private void updateSelectionButtons() {
        boolean selected = table.getSelectedRow() >= 0;
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private String messageOf(RuntimeException ex) {
        return ex.getMessage() == null || ex.getMessage().isEmpty() ? "操作失败，请稍后重试。" : ex.getMessage();
    }
}
