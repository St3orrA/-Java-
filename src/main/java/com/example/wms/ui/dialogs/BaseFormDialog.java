package com.example.wms.ui.dialogs;

import com.example.wms.ui.FormPanel;
import com.example.wms.ui.Theme;
import com.example.wms.ui.Ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;

/**
 * 表单对话框基类：统一标题区、表单区、保存/取消按钮与错误提示。
 */
public abstract class BaseFormDialog extends JDialog {

    protected final FormPanel form = new FormPanel();
    private final JButton saveButton;
    private boolean saved;

    protected BaseFormDialog(Window owner, String title, String subtitle) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(22, 26, 18, 26));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.BOLD, 21));
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.font(Font.PLAIN, 13));
        subtitleLabel.setForeground(Theme.MUTED);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(titleLabel);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitleLabel);
        header.setBorder(new EmptyBorder(0, 0, 14, 0));
        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);

        saveButton = Ui.primaryButton("保存");
        saveButton.addActionListener(e -> {
            try {
                onSave();
            } catch (RuntimeException ex) {
                String message = ex.getMessage();
                showError(message == null || message.isEmpty() ? "保存失败，请稍后重试。" : message);
            }
        });

        JButton cancelButton = Ui.secondaryButton("取消");
        cancelButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(16, 0, 0, 0));
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        root.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(saveButton);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    protected abstract void onSave();

    protected void finishLayout() {
        pack();
        setLocationRelativeTo(getOwner());
    }

    protected void markSaved() {
        saved = true;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "提示", JOptionPane.WARNING_MESSAGE);
    }
}
