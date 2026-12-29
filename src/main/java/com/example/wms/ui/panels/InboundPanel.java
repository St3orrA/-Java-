package com.example.wms.ui.panels;

import com.example.wms.entity.Goods;
import com.example.wms.entity.InboundRecord;
import com.example.wms.service.GoodsService;
import com.example.wms.service.InboundService;
import com.example.wms.ui.CardPanel;
import com.example.wms.ui.EmptyStateTable;
import com.example.wms.ui.Theme;
import com.example.wms.ui.Ui;
import com.example.wms.ui.dialogs.InboundDialog;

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
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

/**
 * 入库管理界面。
 */
public class InboundPanel extends JPanel {

    private final InboundService service = new InboundService();
    private final GoodsService goodsService = new GoodsService();
    private final String operator;

    private final JTextField searchField = Ui.searchField("输入入库单号 / 货物编号 / 名称 / 来源");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"入库单号", "货物编号", "货物名称", "库位", "数量", "单位", "来源", "入库时间", "操作人", "备注"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new EmptyStateTable(tableModel, "暂无入库记录，点击右上角“新增入库”办理第一笔入库");
    private final JLabel footerLabel = new JLabel("共 0 条记录");
    private List<InboundRecord> records = new ArrayList<>();

    public InboundPanel(String operator) {
        this.operator = operator;
        setLayout(new BorderLayout());
        setOpaque(false);

        JButton addButton = Ui.primaryButton("新增入库");
        addButton.addActionListener(e -> openAddDialog());
        add(Ui.pageHeader("入库管理",
                "登记入库并管理入库记录；每次入库都会增加对应库位的库存。",
                addButton), BorderLayout.NORTH);

        Ui.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        Ui.setColumnWidths(table, 130, 80, 140, 85, 55, 55, 115, 140, 80, 110);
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
        footerPanel.add(footerLabel, BorderLayout.WEST);

        CardPanel card = new CardPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 12, 18));
        card.add(searchRow, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(footerPanel, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            records = service.list(searchField.getText());
            tableModel.setRowCount(0);
            for (InboundRecord record : records) {
                tableModel.addRow(new Object[]{
                        record.getInboundNo(),
                        record.getGoodsNo(),
                        record.getGoodsName(),
                        record.getLocation(),
                        record.getQuantity(),
                        record.getUnit(),
                        record.getSource(),
                        Ui.formatDateTime(record.getInboundTime()),
                        record.getOperator(),
                        record.getRemark()
                });
            }
            footerLabel.setText("共 " + records.size() + " 条记录");
            table.clearSelection();
        } catch (RuntimeException ex) {
            records = new ArrayList<>();
            tableModel.setRowCount(0);
            footerLabel.setText("加载失败");
            Ui.showError(this, "查询入库记录失败：" + messageOf(ex));
        }
    }

    private void openAddDialog() {
        try {
            List<Goods> goodsList = goodsService.list("");
            if (goodsList.isEmpty()) {
                Ui.showInfo(this, "还没有货物信息，请先到“货物信息管理”中新增货物。");
                return;
            }
            Window owner = SwingUtilities.getWindowAncestor(this);
            InboundDialog dialog = new InboundDialog(owner, service, goodsList, operator);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                refreshData();
                Ui.showInfo(this, "入库成功，库存已增加。");
            }
        } catch (RuntimeException ex) {
            Ui.showError(this, "打开入库窗口失败：" + messageOf(ex));
        }
    }

    private String messageOf(RuntimeException ex) {
        return ex.getMessage() == null || ex.getMessage().isEmpty() ? "操作失败，请稍后重试。" : ex.getMessage();
    }
}
