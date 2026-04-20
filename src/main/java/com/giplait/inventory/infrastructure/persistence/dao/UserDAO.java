package com.giplait.inventory.infrastructure.persistence.dao;



import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import com.giplait.inventory.domain.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object pour l'entité User.
 * Utilise DatabaseConfig pour les connexions à la base de données.
 */
public class UserDAO {

    /**
     * Authentifie un utilisateur
     * @param username Nom d'utilisateur
     * @param password Mot de passe en clair
     * @return Optional contenant l'utilisateur si authentifié
     */
    public Optional<User> authenticate(String username, String password) {
        System.out.println("🔍 [UserDAO] Tentative pour: " + username);

        String sql = "SELECT id, username, password_hash, full_name, email, role, active, created_at, last_login " +
                "FROM utilisateur WHERE username = ? AND active = TRUE";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                System.out.println("🔍 [UserDAO] Hash stocké: " + storedHash);
                boolean match = BCrypt.checkpw(password, storedHash);
                System.out.println("🔍 [UserDAO] BCrypt vérification: " + match);
                System.out.println(match);

                if (match) {
                    System.out.println("✅ [UserDAO] Authentification réussie!");
                    User user = mapResultSetToUser(rs);
                    updateLastLogin(user.getId());
                    return Optional.of(user);
                } else {
                    System.out.println("❌ [UserDAO] Mot de passe incorrect");
                }
            } else {
                System.out.println("❌ [UserDAO] Utilisateur non trouvé: " + username);
            }
        } catch (SQLException e) {
            System.err.println("❌ [UserDAO] Erreur SQL: " + e.getMessage());
            e.printStackTrace();
        }
        return Optional.empty();
    }
    /**
     * Récupère un utilisateur par son ID
     */
    public Optional<User> findById(int id) {
        String sql = "SELECT id, username, password_hash, full_name, email, role, active, created_at, last_login " +
                "FROM utilisateur WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    /**
     * Récupère un utilisateur par son nom d'utilisateur
     */
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, password_hash, full_name, email, role, active, created_at, last_login " +
                "FROM utilisateur WHERE username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    /**
     * Récupère tous les utilisateurs actifs
     */
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, password_hash, full_name, email, role, active, created_at, last_login " +
                "FROM utilisateur WHERE active = TRUE ORDER BY full_name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * Crée un nouvel utilisateur
     * @param user Utilisateur sans ID
     * @param plainPassword Mot de passe en clair (sera hashé)
     * @return Utilisateur créé avec ID généré
     */
    public User create(User user, String plainPassword) {
        String sql = "INSERT INTO utilisateur (username, password_hash, full_name, email, role, active) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, BCrypt.hashpw(plainPassword, BCrypt.gensalt()));
            System.out.println();
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getRole().name());
            stmt.setBoolean(6, user.isActive());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getInt(1));
                }
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Met à jour un utilisateur
     */
    public boolean update(User user) {
        String sql = "UPDATE utilisateur SET full_name = ?, email = ?, role = ?, active = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getRole().name());
            stmt.setBoolean(4, user.isActive());
            stmt.setInt(5, user.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Change le mot de passe d'un utilisateur
     */
    public boolean changePassword(int userId, String newPassword) {
        String sql = "UPDATE utilisateur SET password_hash = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, BCrypt.hashpw(newPassword, BCrypt.gensalt()));
            stmt.setInt(2, userId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Supprime (désactive) un utilisateur
     */
    public boolean delete(int userId) {
        String sql = "UPDATE utilisateur SET active = FALSE WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Met à jour la date de dernière connexion
     */
    private void updateLastLogin(int userId) {
        String sql = "UPDATE utilisateur SET last_login = NOW() WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Convertit un ResultSet en objet User
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setRole(User.UserRole.valueOf(rs.getString("role")));
        user.setActive(rs.getBoolean("active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) user.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) user.setLastLogin(lastLogin.toLocalDateTime());

        return user;
    }
}