package ui;

import service.AuthService;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;

public class RegisterFrame extends JFrame {

    private final AuthService authService = new AuthService();
    private final JTextField fullnameField = UiStyle.textField(22);
    private final JTextField emailField = UiStyle.textField(22);
    private final JPasswordField passwordField = UiStyle.passwordField(22);

    public RegisterFrame() {
        super("Магазин оптики — Регистрация");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 580);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG);
        root.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel card = UiStyle.cardPanel();
        card.setLayout(new BorderLayout(0, 16));

        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setOpaque(false);
        header.add(UiStyle.titleLabel("Регистрация"), BorderLayout.NORTH);
        header.add(UiStyle.subtitleLabel("Создайте аккаунт покупателя"), BorderLayout.CENTER);
        card.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        // ФИО LABEL
        form.add(UiStyle.fieldLabel("ФИО"));
        form.add(Box.createVerticalStrut(4));

        // ФИО FIELD
        form.add(fullnameField);
        form.add(Box.createVerticalStrut(12));

        // EMAIL LABEL
        form.add(UiStyle.fieldLabel("Email"));
        form.add(Box.createVerticalStrut(4));

        // EMAIL FIELD
        form.add(emailField);
        form.add(Box.createVerticalStrut(12));

        // PASSWORD LABEL
        form.add(UiStyle.fieldLabel("Пароль (мин. 6 символов)"));
        form.add(Box.createVerticalStrut(4));

        // PASSWORD FIELD
        form.add(passwordField);

        card.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));
        buttons.setOpaque(false);

        JButton registerBtn = UiStyle.primaryButton("Зарегистрироваться");
        registerBtn.addActionListener(e -> register());
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttons.add(registerBtn);
        buttons.add(Box.createVerticalStrut(8));

        JButton backBtn = UiStyle.secondaryButton("Назад ко входу");
        backBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttons.add(backBtn);

        card.add(buttons, BorderLayout.SOUTH);
        root.add(card, BorderLayout.CENTER);
        add(root);

        getRootPane().setDefaultButton(registerBtn);
    }

    private void register() {
        try {
            authService.register(fullnameField.getText(), emailField.getText(), new String(passwordField.getPassword()));
            JOptionPane.showMessageDialog(this, "Регистрация успешна. Войдите в систему.", "Успех", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new LoginFrame().setVisible(true);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка БД: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}
