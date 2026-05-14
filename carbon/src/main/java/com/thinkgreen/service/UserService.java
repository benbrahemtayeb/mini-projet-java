package com.thinkgreen.service;
import com.thinkgreen.dao.UserDAO;
import com.thinkgreen.model.User;
import java.sql.SQLException;
import java.util.Optional;
public class UserService {
    private final UserDAO userDAO = new UserDAO();
    public User authenticate(String email, String password) throws SQLException {
        if (email == null || email.isBlank())    throw new IllegalArgumentException("L'email est obligatoire.");
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Le mot de passe est obligatoire.");

        Optional<User> user = userDAO.authenticate(email.trim(), password);
        if (user.isEmpty()) throw new IllegalArgumentException("Email ou mot de passe incorrect.");
        return user.get();
    }
    public User register(String username, String email, String password, String confirmPassword) throws SQLException {
        if (username == null || username.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Tous les champs sont obligatoires.");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Format d'email invalide.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas.");
        }
        if (userDAO.existsByEmailOrUsername(email.trim(), username.trim())) {
            throw new IllegalArgumentException("Cet email ou ce nom d'utilisateur est déjà utilisé.");
        }


        User user = new User();
        user.setUsername(username.trim());
        user.setEmail(email.trim());
        user.setPassword(password);
        return userDAO.save(user);
    }
}
