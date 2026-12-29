package com.example.wms.ui.dialogs;

import com.example.wms.entity.Goods;
import com.example.wms.exception.BusinessException;
import com.example.wms.service.InboundService;
import com.example.wms.ui.Ui;
import com.example.wms.util.Locations;

import javax.swing.JComboBox;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

/**
 * 新增入库单对话框。
 */
public class InboundDialog extends BaseFormDialog {

    private final InboundService inboundService;
    private final String operator;

    private final JComboBox<GoodsChoice> goodsBox;
    private final JComboBox<String> locationBox = Ui.comboBox(Locations.ALL);
    private final JTextField quantityField = Ui.formTextField();
    private final JTextField sourceField = Ui.formTextField();
    private final JTextArea remarkArea = Ui.textArea(3);

    public InboundDialog(Window owner, InboundService inboundService, List<Goods> goodsList, String operator) {
        super(owner, "新增入库", "选择货物和库位、填写数量；保存后库存立即增加。");
        this.inboundService = inboundService;
        this.operator = operator;

        List<GoodsChoice> choices = new ArrayList<>();
        for (Goods goods : goodsList) {
            choices.add(new GoodsChoice(goods));
        }
        this.goodsBox = Ui.comboBox(choices);
        quantityField.setText("1");

        form.addRow("货物 *", goodsBox);
        form.addRow("入库库位 *", locationBox);
        form.addRow("入库数量 *", quantityField);
        form.addRow("来源 / 快递公司", sourceField);
        form.addRow("备注", Ui.textAreaScroll(remarkArea));
        form.addNote("入库单号和入库时间由系统自动生成；入库记录保存后不可修改或删除。");
        finishLayout();
    }

    @Override
    protected void onSave() {
        GoodsChoice choice = (GoodsChoice) goodsBox.getSelectedItem();
        if (choice == null) {
            throw new BusinessException("请选择要入库的货物。");
        }
        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new BusinessException("入库数量请输入正整数。");
        }

        inboundService.create(choice.goods.getId(), (String) locationBox.getSelectedItem(),
                quantity, sourceField.getText(), operator, remarkArea.getText());
        markSaved();
    }

    private static class GoodsChoice {
        private final Goods goods;

        private GoodsChoice(Goods goods) {
            this.goods = goods;
        }

        @Override
        public String toString() {
            return goods.getGoodsNo() + "  " + goods.getName() + "（单位：" + goods.getUnit() + "）";
        }
    }
}
