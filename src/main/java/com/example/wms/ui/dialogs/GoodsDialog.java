package com.example.wms.ui.dialogs;

import com.example.wms.entity.Goods;
import com.example.wms.exception.BusinessException;
import com.example.wms.service.GoodsService;
import com.example.wms.ui.Ui;

import javax.swing.JComboBox;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.List;

/**
 * 新增 / 编辑货物信息。
 */
public class GoodsDialog extends BaseFormDialog {

    private static final List<String> CATEGORIES = List.of("文件", "日用品", "电子产品", "服装", "图书", "食品", "其他");
    private static final List<String> UNITS = List.of("件", "箱", "盒", "包", "袋", "本");

    private final GoodsService goodsService;
    private final Goods editingGoods;

    private final JTextField goodsNoField = Ui.formTextField();
    private final JTextField nameField = Ui.formTextField();
    private final JTextField specField = Ui.formTextField();
    private final JTextField weightField = Ui.formTextField();
    private final JTextField ownerField = Ui.formTextField();
    private final JComboBox<String> categoryBox = Ui.comboBox(CATEGORIES);
    private final JComboBox<String> unitBox = Ui.comboBox(UNITS);
    private final JTextArea remarkArea = Ui.textArea(3);

    public GoodsDialog(Window owner, GoodsService goodsService, Goods editingGoods) {
        super(owner,
                editingGoods == null ? "新增货物" : "编辑货物",
                editingGoods == null ? "登记新的货物，保存后即可办理入库。" : "修改货物档案，保存后立即生效。");
        this.goodsService = goodsService;
        this.editingGoods = editingGoods;

        if (editingGoods != null) {
            goodsNoField.setText(editingGoods.getGoodsNo());
            nameField.setText(editingGoods.getName());
            specField.setText(editingGoods.getSpec());
            weightField.setText(Ui.formatWeight(editingGoods.getWeight()));
            ownerField.setText(editingGoods.getOwner());
            remarkArea.setText(editingGoods.getRemark());
            selectValue(categoryBox, editingGoods.getCategory());
            selectValue(unitBox, editingGoods.getUnit());
        } else {
            weightField.setText("0.00");
            categoryBox.setSelectedIndex(0);
            unitBox.setSelectedIndex(0);
        }

        form.addRow("货物编号 *", goodsNoField);
        form.addRow("货物名称 *", nameField);
        form.addRow("货物类型 *", categoryBox);
        form.addRow("规格", specField);
        form.addRow("计量单位 *", unitBox);
        form.addRow("重量（kg）", weightField);
        form.addRow("货主", ownerField);
        form.addRow("备注", Ui.textAreaScroll(remarkArea));
        form.addNote("带 * 为必填项；货物编号必须唯一。");
        finishLayout();
    }

    @Override
    protected void onSave() {
        BigDecimal weight;
        String weightText = weightField.getText().trim();
        if (weightText.isEmpty()) {
            weight = BigDecimal.ZERO;
        } else {
            try {
                weight = new BigDecimal(weightText);
            } catch (NumberFormatException ex) {
                throw new BusinessException("重量请输入数字，例如 0.50。");
            }
        }

        Goods goods = new Goods();
        if (editingGoods != null) {
            goods.setId(editingGoods.getId());
        }
        goods.setGoodsNo(goodsNoField.getText());
        goods.setName(nameField.getText());
        goods.setCategory(selectedText(categoryBox));
        goods.setSpec(specField.getText());
        goods.setUnit(selectedText(unitBox));
        goods.setWeight(weight);
        goods.setOwner(ownerField.getText());
        goods.setRemark(remarkArea.getText());

        if (editingGoods == null) {
            goodsService.add(goods);
        } else {
            goodsService.update(goods);
        }
        markSaved();
    }

    private static void selectValue(JComboBox<String> box, String value) {
        if (value == null) {
            return;
        }
        for (int i = 0; i < box.getItemCount(); i++) {
            if (value.equals(box.getItemAt(i))) {
                box.setSelectedIndex(i);
                return;
            }
        }
        box.addItem(value);
        box.setSelectedItem(value);
    }

    private static String selectedText(JComboBox<String> box) {
        Object value = box.getSelectedItem();
        return value == null ? "" : value.toString();
    }
}
