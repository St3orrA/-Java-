package com.example.wms.ui;

import com.example.wms.service.AuthService;
import com.example.wms.util.DBUtil;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * 登录窗口。第一版只支持一个管理员账号。
 */
public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();
    private final JTextField usernameField = Ui.formTextField();
    private final JPasswordField passwordField = Ui.passwordField();
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton loginButton = Ui.primaryButton("登录系统");

    public LoginFrame() {
        super("快递物流仓库管理系统 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(AppIcons.createWindowIcon());
        setSize(920, 580);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.add(createBrandPanel(), BorderLayout.WEST);
        root.add(createFormPanel(), BorderLayout.CENTER);
        setContentPane(root);

        getRootPane().setDefaultButton(loginButton);
        loginButton.addActionListener(e -> attemptLogin());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                usernameField.requestFocusInWindow();
            }
        });
    }

    private JPanel createBrandPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int width = getWidth();
                    int height = getHeight();
                    g2.setPaint(new GradientPaint(0, 0, new Color(9, 30, 56), width, height, new Color(29, 78, 216)));
                    g2.fillRect(0, 0, width, height);

                    g2.setColor(new Color(255, 255, 255, 16));
                    g2.fillOval(width - 170, -90, 280, 280);
                    g2.setColor(new Color(255, 255, 255, 10));
                    g2.fillOval(-100, height - 170, 250, 250);
                    g2.setColor(new Color(255, 255, 255, 26));
                    g2.drawLine(width - 1, 0, width - 1, height);
                } finally {
                    g2.dispose();
                }
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(360, 0));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel mark = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    AppIcons.paintBrand(g2, 0, 0, 76);
                } finally {
                    g2.dispose();
                }
            }
        };
        mark.setOpaque(false);
        mark.setAlignmentX(Component.LEFT_ALIGNMENT);
        mark.setPreferredSize(new Dimension(76, 76));
        mark.setMaximumSize(new Dimension(76, 76));
        mark.setMinimumSize(new Dimension(76, 76));

        JLabel title1 = brandLabel("快递物流", 30, Font.BOLD, Color.WHITE);
        JLabel title2 = brandLabel("仓库管理系统", 30, Font.BOLD, Color.WHITE);
        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(new Color(96, 165, 250));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setPreferredSize(new Dimension(48, 3));
        divider.setMaximumSize(new Dimension(48, 3));
        JLabel subtitle = brandLabel("EXPRESS LOGISTICS WAREHOUSE", 12, Font.PLAIN, new Color(191, 219, 254));
        JLabel feature = brandLabel("入库登记  ·  库存查询  ·  出库核对", 13, Font.PLAIN, new Color(219, 234, 254));

        content.add(mark);
        content.add(Box.createVerticalStrut(24));
        content.add(title1);
        content.add(Box.createVerticalStrut(2));
        content.add(title2);
        content.add(Box.createVerticalStrut(14));
        content.add(divider);
        content.add(Box.createVerticalStrut(12));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(22));
        content.add(feature);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 42, 0, 24);
        panel.add(content, gbc);
        return panel;
    }

    private JPanel createFormPanel() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("管理员登录");
        title.setFont(Theme.font(Font.BOLD, 27));
        title.setForeground(Theme.TEXT);
        sizeComponent(title, 340, 40);

        JLabel subtitle = new JLabel("登录后管理货物、入库、库存与出库业务");
        subtitle.setFont(Theme.font(Font.PLAIN, 13));
        subtitle.setForeground(Theme.MUTED);
        sizeComponent(subtitle, 340, 20);

        JLabel usernameLabel = new JLabel("管理员账号");
        usernameLabel.setFont(Theme.font(Font.PLAIN, 13));
        usernameLabel.setForeground(Theme.TEXT);
        sizeComponent(usernameLabel, 340, 18);

        JLabel passwordLabel = new JLabel("登录密码");
        passwordLabel.setFont(Theme.font(Font.PLAIN, 13));
        passwordLabel.setForeground(Theme.TEXT);
        sizeComponent(passwordLabel, 340, 18);

        sizeComponent(usernameField, 340, 42);
        sizeComponent(passwordField, 340, 42);
        sizeComponent(errorLabel, 340, 22);
        errorLabel.setFont(Theme.font(Font.PLAIN, 12));
        errorLabel.setForeground(Theme.DANGER);

        sizeComponent(loginButton, 340, 44);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("默认账号：" + AuthService.ADMIN_USERNAME + "　默认密码：" + AuthService.ADMIN_PASSWORD);
        hint.setFont(Theme.font(Font.PLAIN, 12));
        hint.setForeground(Theme.MUTED);
        sizeComponent(hint, 340, 18);

        JLabel dbHint = new JLabel("首次运行前请启动 MySQL 并导入 sql/express_wms.sql");
        dbHint.setFont(Theme.font(Font.PLAIN, 12));
        dbHint.setForeground(Theme.MUTED_LIGHT);
        sizeComponent(dbHint, 340, 18);

        form.add(title);
        form.add(Box.createVerticalStrut(6));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(26));
        form.add(usernameLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(14));
        form.add(passwordLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(7));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(loginButton);
        form.add(Box.createVerticalStrut(18));
        form.add(hint);
        form.add(Box.createVerticalStrut(4));
        form.add(dbHint);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        right.add(form, gbc);
        return right;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        errorLabel.setText(" ");

        if (username.isEmpty()) {
            errorLabel.setText("请输入管理员账号。");
            usernameField.requestFocusInWindow();
            return;
        }
        if (password.isEmpty()) {
            errorLabel.setText("请输入登录密码。");
            passwordField.requestFocusInWindow();
            return;
        }
        if (!authService.login(username, password)) {
            errorLabel.setText("账号或密码错误，请重试。");
            passwordField.requestFocusInWindow();
            passwordField.selectAll();
            return;
        }

        loginButton.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            DBUtil.testConnection();
            MainFrame mainFrame = new MainFrame(username);
            mainFrame.setVisible(true);
            dispose();
        } catch (Exception ex) {
            setCursor(Cursor.getDefaultCursor());
            loginButton.setEnabled(true);
            errorLabel.setText("数据库连接失败，请检查 MySQL 服务与数据库配置。");
            String detail = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
            Ui.showError(this, "数据库连接失败，无法进入系统。\n\n"
                    + "请检查：\n"
                    + "1. MySQL 服务是否已经启动；\n"
                    + "2. 是否已执行 sql/express_wms.sql 初始化数据库；\n"
                    + "3. src/main/resources/db.properties 中的连接信息是否正确。\n\n"
                    + "错误信息：" + detail);
            passwordField.selectAll();
            passwordField.requestFocusInWindow();
        }
    }

    private static JLabel brandLabel(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private static void sizeComponent(JComponent component, int width, int height) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setPreferredSize(new Dimension(width, height));
        component.setMaximumSize(new Dimension(width, height));
        component.setMinimumSize(new Dimension(width, height));
    }
}
