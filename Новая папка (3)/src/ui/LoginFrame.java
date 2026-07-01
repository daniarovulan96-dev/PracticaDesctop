package ui;

import model.User;
import service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.Dimension;

public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();

    private final JTextField emailField = UiStyle.textField(22);
    private final JPasswordField passwordField = UiStyle.passwordField(22);

    public LoginFrame() {
        super("Магазин оптики — Вход");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 480);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG);
        root.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel card = new JPanel();
        card.setBackground(UiTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(20, 28, 20, 28)
        ));
        card.setLayout(new BorderLayout(0, 30));

        // HEADER
        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setOpaque(false);
        header.add(UiStyle.titleLabel("Магазин оптики"), BorderLayout.NORTH);
        header.add(UiStyle.subtitleLabel("Войдите в свой аккаунт"), BorderLayout.CENTER);

        card.add(header, BorderLayout.NORTH);

        // =========================
        // FORM (ИСПРАВЛЕНО ПОЛНОСТЬЮ)
        // =========================
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        // EMAIL LABEL
        form.add(UiStyle.fieldLabel("Email"));
        form.add(Box.createVerticalStrut(4));

        // EMAIL FIELD
        form.add(emailField);
        form.add(Box.createVerticalStrut(8));

        // PASSWORD LABEL
        form.add(UiStyle.fieldLabel("Пароль"));
        form.add(Box.createVerticalStrut(4));

        // PASSWORD FIELD
        form.add(passwordField);

        card.add(form, BorderLayout.CENTER);

        // =========================
        // BUTTONS
        // =========================
        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));
        buttons.setOpaque(false);

        JButton loginBtn = UiStyle.primaryButton("Войти");
        loginBtn.addActionListener(e -> login());
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setPreferredSize(new Dimension(160, 32));

        JButton registerBtn = UiStyle.secondaryButton("Создать аккаунт");
        registerBtn.addActionListener(e -> {
            dispose();
            new RegisterFrame().setVisible(true);
        });
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setPreferredSize(new Dimension(160, 32));

        buttons.add(loginBtn);
        buttons.add(Box.createVerticalStrut(8));
        buttons.add(registerBtn);

        card.add(buttons, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);
        add(root);

        getRootPane().setDefaultButton(loginBtn);
    }

    private void login() {
        try {
            String email = emailField.getText();
            String password = new String(passwordField.getPassword());

            User user = authService.login(email, password);

            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Неверный email или пароль",
                        "Ошибка",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            dispose();

            if (user.isAdmin()) {
                new AdminFrame(user).setVisible(true);
            } else {
                new UserFrame(user).setVisible(true);
            }

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка БД: " + ex.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}