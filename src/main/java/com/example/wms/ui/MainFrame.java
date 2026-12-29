package com.example.wms.ui;

import com.example.wms.ui.panels.GoodsPanel;
import com.example.wms.ui.panels.InboundPanel;
import com.example.wms.ui.panels.InventoryPanel;
import com.example.wms.ui.panels.OutboundPanel;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 主窗口：顶部栏 + 左侧导航 + 四个业务面板。
 */
public class MainFrame extends JFrame {

    private final String operator;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();

    private final GoodsPanel goodsPanel;
    private final InboundPanel inboundPanel;
    private final InventoryPanel inventoryPanel;
    private final OutboundPanel outboundPanel;

    public MainFrame(String operator) {
        super("快递物流仓库管理系统");
        this.operator = operator;
        this.goodsPanel = new GoodsPanel();
        this.inboundPanel = new InboundPanel(operator);
        this.inventoryPanel = new InventoryPanel();
        this.outboundPanel = new OutboundPanel(operator);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(AppIcons.createWindowIcon());
        setMinimumSize(new Dimension(1120, 720));
        setSize(1320, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createTopBar(), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Theme.BG);
        body.add(createSidebar(), BorderLayout.WEST);
        body.add(createContent(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        installShortcuts();
        showModule("goods");
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                goodsPanel.requestInitialFocus();
            }
        });
    }

    /**
     * Ctrl+1..4 快速切换货物、入库、库存、出库。
     */
    private void installShortcuts() {
        bindShortcut(KeyEvent.VK_1, "goods");
        bindShortcut(KeyEvent.VK_2, "inbound");
        bindShortcut(KeyEvent.VK_3, "inventory");
        bindShortcut(KeyEvent.VK_4, "outbound");
    }

    private void bindShortcut(int keyCode, String module) {
        String actionKey = "show-" + module;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(keyCode, InputEvent.CTRL_DOWN_MASK), actionKey);
        getRootPane().getActionMap().put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showModule(module);
            }
        });
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setPreferredSize(new Dimension(0, 72));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(0, 22, 0, 22)));

        JPanel brand = new JPanel(new GridBagLayout());
        brand.setOpaque(false);

        JPanel mark = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    AppIcons.paintBrand(g2, 0, 0, 40);
                } finally {
                    g2.dispose();
                }
            }
        };
        mark.setOpaque(false);
        mark.setPreferredSize(new Dimension(40, 40));
        mark.setMaximumSize(new Dimension(40, 40));
        mark.setMinimumSize(new Dimension(40, 40));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("快递物流仓库管理系统");
        title.setFont(Theme.font(Font.BOLD, 18));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("EXPRESS LOGISTICS WAREHOUSE");
        subtitle.setFont(Theme.font(Font.PLAIN, 11));
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(subtitle);

        GridBagConstraints brandConstraints = new GridBagConstraints();
        brandConstraints.gridx = 0;
        brandConstraints.gridy = 0;
        brandConstraints.anchor = GridBagConstraints.WEST;
        brandConstraints.insets = new Insets(0, 0, 0, 12);
        brand.add(mark, brandConstraints);

        brandConstraints.gridx = 1;
        brandConstraints.insets = new Insets(0, 0, 0, 0);
        brand.add(textPanel, brandConstraints);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);

        JPanel userContent = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userContent.setOpaque(false);

        JLabel userLabel = new JLabel("当前操作员：" + operator);
        userLabel.setFont(Theme.font(Font.PLAIN, 13));
        userLabel.setForeground(Theme.TEXT);

        JButton logoutButton = Ui.secondaryButton("退出登录");
        logoutButton.addActionListener(e -> logout());

        userContent.add(userLabel);
        userContent.add(logoutButton);
        right.add(userContent);

        bar.add(brand, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(212, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(22, 12, 18, 12));

        JLabel menuLabel = new JLabel("业务菜单");
        menuLabel.setFont(Theme.font(Font.BOLD, 12));
        menuLabel.setForeground(new Color(126, 151, 182));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuLabel.setBorder(new EmptyBorder(0, 10, 0, 0));
        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(14));

        addNav(sidebar, "goods", "货物信息", "box");
        addNav(sidebar, "inbound", "入库管理", "inbound");
        addNav(sidebar, "inventory", "库存管理", "inventory");
        addNav(sidebar, "outbound", "出库管理", "outbound");

        sidebar.add(Box.createVerticalGlue());
        JLabel versionLabel = new JLabel("v0.3.0  ·  桌面版");
        versionLabel.setFont(Theme.font(Font.PLAIN, 12));
        versionLabel.setForeground(new Color(96, 123, 154));
        versionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        versionLabel.setBorder(new EmptyBorder(0, 10, 0, 0));
        sidebar.add(versionLabel);
        return sidebar;
    }

    private void addNav(JPanel sidebar, String key, String text, String iconName) {
        NavButton button = new NavButton(text, iconName);
        button.addActionListener(e -> showModule(key));
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(6));
        navButtons.put(key, button);
    }

    private JPanel createContent() {
        contentCards.setBackground(Theme.BG);
        contentCards.setBorder(new EmptyBorder(22, 24, 22, 24));
        contentCards.add(goodsPanel, "goods");
        contentCards.add(inboundPanel, "inbound");
        contentCards.add(inventoryPanel, "inventory");
        contentCards.add(outboundPanel, "outbound");
        return contentCards;
    }

    public void showModule(String key) {
        cardLayout.show(contentCards, key);
        for (Map.Entry<String, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setSelected(entry.getKey().equals(key));
        }
        switch (key) {
            case "goods":
                goodsPanel.refreshData();
                break;
            case "inbound":
                inboundPanel.refreshData();
                break;
            case "inventory":
                inventoryPanel.refreshData();
                break;
            case "outbound":
                outboundPanel.refreshData();
                break;
            default:
                break;
        }
    }

    private void logout() {
        if (!Ui.confirm(this, "确定退出当前管理员登录吗？", "退出登录")) {
            return;
        }
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
