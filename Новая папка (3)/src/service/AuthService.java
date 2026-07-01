package service;

import dao.AuditLogDao;
import dao.UserDao;
import model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

public class AuthService {

    private final UserDao userDao = new UserDao();
    private final AuditLogDao auditLogDao = new AuditLogDao();

    public User register(String fullname, String email, String password) throws SQLException {
        if (fullname == null || fullname.isBlank()) {
            throw new IllegalArgumentException("Введите ФИО");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Введите email");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Пароль минимум 6 символов");
        }
        if (userDao.findByEmail(email.trim()) != null) {
            throw new IllegalArgumentException("Email уже зарегистрирован");
        }

        User user = new User();
        user.setFullname(fullname.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(hashPassword(password));
        user.setRole("USER");
        userDao.insert(user);

        auditLogDao.insert(user.getId(), "REGISTER", "OK: " + user.getEmail());
        return user;
    }

    public User login(String email, String password) throws SQLException {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Введите email и пароль");
        }

        User user = userDao.findByEmail(email.trim().toLowerCase());
        if (user == null || !user.getPasswordHash().equals(hashPassword(password))) {
            throw new IllegalArgumentException("Неверный email или пароль");
        }

        auditLogDao.insert(user.getId(), "LOGIN", "OK: " + user.getEmail());
        return user;
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 недоступен", e);
        }
    }
}
