package com.example.wms.ui.dialogs;

import com.example.wms.entity.InventoryItem;
import com.example.wms.exception.BusinessException;
import com.example.wms.service.OutboundService;
import com.example.wms.ui.Ui;

import javax.swing.JComboBox;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

/**
 * 新增出库单对话框。
 */
public class OutboundDialog extends BaseFormDialog {

    private final OutboundService outboundService;
    private final String operator;

    private final JComboBox<InventoryChoice> inventoryBox;
    private final JTextField quantityField = Ui.formTextField();
    private final JTextField targetField = Ui.formTextField();
    private final JTextArea remarkArea = Ui.textArea(3);

    public OutboundDialog(Window owner, OutboundService outboundService, List<InventoryItem> inventoryList,
                          String operator) {
        super(owner, "新增出库", "选择一条库存记录、填写数量；保存后库存立即减少。");
        this.outboundService = outboundService;
        this.operator = operator;

        List<InventoryChoice> choices = new ArrayList<>();
        for (InventoryItem item : inventoryList) {
            choices.add(new InventoryChoice(item));
        }
        this.inventoryBox = Ui.comboBox(choices);
        quantityField.setText("1");

        form.addRow("库存记录 *", inventoryBox);
        form.addRow("出库数量 *", quantityField);
        form.addRow("去向 / 客户 *", targetField);
        form.addRow("备注", Ui.textAreaScroll(remarkArea));
        form.addNote("出库数量不能超过当前库存；出库记录保存后不可修改或删除。");
        finishLayout();
    }

    @Override
    protected void onSave() {
        InventoryChoice choice = (InventoryChoice) inventoryBox.getSelectedItem();
        if (choice == null) {
            throw new BusinessException("请选择要出库的库存记录。");
        }
        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new BusinessException("出库数量请输入正整数。");
        }

        outboundService.create(choice.item.getId(), quantity, targetField.getText(),
                operator, remarkArea.getText());
        markSaved();
    }

    private static class InventoryChoice {
        private final InventoryItem item;

        private InventoryChoice(InventoryItem item) {
            this.item = item;
        }

        @Override
        public String toString() {
            return item.getGoodsNo() + "  " + item.getName()
                    + "  |  库位 " + item.getLocation()
                    + "  |  可出 " + item.getQuantity() + " " + item.getUnit();
        }
    }
}
