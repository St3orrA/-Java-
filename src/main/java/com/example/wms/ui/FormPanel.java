package com.example.wms.ui;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * 对话框表单布局：一行标签 + 一行输入控件。
 */
public class FormPanel extends JPanel {

    private final GridBagConstraints constraints = new GridBagConstraints();
    private int row;

    public FormPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
    }

    public void addRow(String labelText, JComponent component) {
        constraints.gridy = row++;
        constraints.insets = new Insets(0, 0, 4, 0);
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.font(Font.PLAIN, 13));
        label.setForeground(Theme.TEXT);
        add(label, constraints);

        constraints.gridy = row++;
        constraints.insets = new Insets(0, 0, 11, 0);
        add(component, constraints);
    }

    public void addNote(String text) {
        constraints.gridy = row++;
        constraints.insets = new Insets(2, 0, 0, 0);
        JLabel note = new JLabel(text);
        note.setFont(Theme.font(Font.PLAIN, 12));
        note.setForeground(Theme.MUTED);
        add(note, constraints);
    }
}
