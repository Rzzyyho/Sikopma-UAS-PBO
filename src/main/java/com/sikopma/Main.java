
package com.sikopma;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.sikopma.view.LoginFrame;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
                );

            } catch (Exception e) {

                System.err.println(
                    "Gagal mengatur tampilan: "
                    + e.getMessage()
                );
            }

            new LoginFrame().setVisible(true);
        });
    }
}
