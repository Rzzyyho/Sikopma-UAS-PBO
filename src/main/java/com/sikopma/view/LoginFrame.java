
package com.sikopma.view;

import com.sikopma.model.Petugas;
import com.sikopma.service.LoginService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;

public class LoginFrame extends JFrame {

    private final JTextField txtUsername =
            new JTextField(20);

    private final JPasswordField txtPassword =
            new JPasswordField(20);

    private final LoginService loginService =
            new LoginService();

    public LoginFrame() {

        setTitle("SiKopma - Login Petugas");
        setSize(420, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponent();
    }

    private void initComponent() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel judul = new JLabel(
            "SIKOPMA",
            SwingConstants.CENTER
        );

        judul.setFont(
            new Font("Arial", Font.BOLD, 25)
        );

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        panel.add(judul, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 1;

        panel.add(new JLabel("Username"), gbc);

        gbc.gridx = 1;

        panel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;

        panel.add(new JLabel("Password"), gbc);

        gbc.gridx = 1;

        panel.add(txtPassword, gbc);

        JButton btnLogin = new JButton("Login");

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;

        panel.add(btnLogin, gbc);

        btnLogin.addActionListener(
            e -> prosesLogin()
        );

        txtPassword.addActionListener(
            e -> prosesLogin()
        );

        add(panel);
    }

    private void prosesLogin() {

        String username = txtUsername.getText().trim();

        char[] passwordChars =
                txtPassword.getPassword();

        if (username.isBlank()
                || passwordChars.length == 0) {

            JOptionPane.showMessageDialog(
                this,
                "Username dan password wajib diisi.",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            Arrays.fill(passwordChars, '\0');
            return;
        }

        try {

            String password = new String(passwordChars);

            Petugas petugas =
                    loginService.login(username, password);

            if (petugas == null) {

                JOptionPane.showMessageDialog(
                    this,
                    "Username atau password salah.",
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE
                );

                txtPassword.setText("");
                return;
            }

            JOptionPane.showMessageDialog(
                this,
                "Selamat datang, " + petugas.getNama()
            );

            dispose();

            new MainFrame(petugas).setVisible(true);

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Tidak dapat mengakses database:\n"
                    + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }
}
