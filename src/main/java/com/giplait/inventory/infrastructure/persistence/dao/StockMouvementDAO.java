package com.giplait.inventory.infrastructure.persistence.dao;

import com.giplait.inventory.application.dto.StockMovementDTO;
import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StockMouvementDAO {
    private static final Logger logger = LoggerFactory.getLogger(StockMouvementDAO.class);

    /**
     * Crée un mouvement de stock avec les nouvelles colonnes source/destination
     */
    public StockMovementDTO create(StockMovementDTO movement) {
        String sql = "INSERT INTO stock_movement (movement_type, source_name, destination_name, product_id, quantity, user_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, movement.getMovementType());
            stmt.setString(2, movement.getSourceName());      // ✅ SOURCE
            stmt.setString(3, movement.getDestinationName()); // ✅ DESTINATION
            stmt.setLong(4, movement.getProductId());
            stmt.setBigDecimal(5, movement.getQuantity());
            stmt.setInt(6, movement.getUserId());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    movement.setId(generatedKeys.getLong(1));
                    movement.setMovementDate(LocalDateTime.now());
                }
                return movement;
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la création du mouvement : {}", e.getMessage());
        }
        return null;
    }

    /**
     * Récupère tous les mouvements (utilisé pour ton tableau principal)
     */
    public List<StockMovementDTO> findAll() {
        List<StockMovementDTO> movements = new ArrayList<>();
        String sql = "SELECT sm.id, sm.movement_type, sm.source_type, sm.source_name, " +
                "sm.destination_type, sm.destination_name, " +
                "sm.product_id, sm.quantity, sm.movement_date, sm.user_id, " +
                "p.name as product_name, p.sku as product_sku, p.unit, " +
                "u.full_name as user_name " +
                "FROM stock_movement sm " +
                "LEFT JOIN product p ON sm.product_id = p.id " +
                "LEFT JOIN utilisateur u ON sm.user_id = u.id " +
                "ORDER BY sm.movement_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                movements.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la récupération de tous les mouvements", e);
        }

        return movements;

    }

    /**
     * Récupère les mouvements d'un produit spécifique
     */
    public List<StockMovementDTO> findByProductId(Long productId) {
        List<StockMovementDTO> movements = new ArrayList<>();
        String sql = "SELECT sm.*, p.name as product_name, p.sku as product_sku, p.unit, u.full_name as user_name " +
                "FROM stock_movement sm " +
                "LEFT JOIN product p ON sm.product_id = p.id " +
                "LEFT JOIN utilisateur u ON sm.user_id = u.id " +
                "WHERE sm.product_id = ? " +
                "ORDER BY sm.movement_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, productId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                movements.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la récupération des mouvements par produit", e);
        }
        return movements;
    }

    /**
     * Récupère les mouvements d'une période donnée
     */
    public List<StockMovementDTO> findByDateRange(LocalDateTime start, LocalDateTime end) {
        List<StockMovementDTO> movements = new ArrayList<>();
        String sql = "SELECT sm.*, p.name as product_name, p.sku as product_sku, p.unit, u.full_name as user_name " +
                "FROM stock_movement sm " +
                "LEFT JOIN product p ON sm.product_id = p.id " +
                "LEFT JOIN utilisateur u ON sm.user_id = u.id " +
                "WHERE sm.movement_date BETWEEN ? AND ? " +
                "ORDER BY sm.movement_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(start));
            stmt.setTimestamp(2, Timestamp.valueOf(end));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                movements.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la récupération des mouvements par période", e);
        }
        return movements;
    }

    /**
     * Méthode unique de mapping pour éviter les répétitions et erreurs
     */
    private StockMovementDTO mapResultSet(ResultSet rs) throws SQLException {
        StockMovementDTO dto = new StockMovementDTO();
        dto.setId(rs.getLong("id"));
        dto.setMovementType(rs.getString("movement_type"));

        // Nouveaux champs pour Source et Destination
        dto.setSourceType(rs.getString("source_type"));
        dto.setSourceName(rs.getString("source_name"));
        dto.setDestinationType(rs.getString("destination_type"));
        dto.setDestinationName(rs.getString("destination_name"));

        dto.setProductId(rs.getLong("product_id"));
        dto.setProductName(rs.getString("product_name"));
        dto.setProductSku(rs.getString("product_sku"));
        dto.setQuantity(rs.getBigDecimal("quantity"));
        dto.setUnit(rs.getString("unit"));

        dto.setUserId(rs.getInt("user_id"));
        dto.setUserName(rs.getString("user_name"));


        Timestamp ts = rs.getTimestamp("movement_date");
        if (ts != null) {
            dto.setMovementDate(ts.toLocalDateTime());
        }

        dto.setSourceName(rs.getString("source_name"));
        dto.setDestinationName(rs.getString("destination_name"));

        // 🔍 DEBUG
        System.out.println("🔍 Mapping: id=" + dto.getId() +
                ", source=" + dto.getSourceName() +
                ", dest=" + dto.getDestinationName() +
                ", unit=" + dto.getUnit());

        return dto;
    }
}