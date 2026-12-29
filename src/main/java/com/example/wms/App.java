package com.example.wms;

import com.example.wms.ui.LoginFrame;
import com.example.wms.ui.Ui;

import javax.swing.SwingUtilities;

/**
 * 程序入口。
 */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ui.setupLookAndFeel();
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
