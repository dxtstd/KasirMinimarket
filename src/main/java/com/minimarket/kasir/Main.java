package com.warung.kasir;

import com.warung.kasir.view.LoginFrame;
import com.warung.kasir.view.Ui;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception exception) {
                System.err.println("Tidak dapat menggunakan tampilan sistem: " + exception.getMessage());
            }
            Ui.installDefaults();
            new LoginFrame().setVisible(true);
        });
    }
}
