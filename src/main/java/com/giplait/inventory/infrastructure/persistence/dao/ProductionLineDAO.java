package com.giplait.inventory.infrastructure.persistence.dao;

import com.giplait.inventory.domain.model.ProductionLine;
import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductionLineDAO {

    private static final Logger logger = LoggerFactory.getLogger(ProductionLineDAO.class);

    public List<ProductionLine> findAllActive() {
        List<ProductionLine> lines = new ArrayList<>();
        String sql = "SELECT * FROM production_line WHERE active = TRUE ORDER BY code";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lines.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding active production lines", e);
        }
        return lines;
    }

    public List<ProductionLine> findAll() {
        List<ProductionLine> lines = new ArrayList<>();
        String sql = "SELECT * FROM production_line ORDER BY code";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lines.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all production lines", e);
        }
        return lines;
    }

    public Optional<ProductionLine> findById(Long id) {
        String sql = "SELECT * FROM production_line WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding production line by id", e);
        }
        return Optional.empty();
    }

    public List<ProductionLine> findByType(String type) {
        List<ProductionLine> lines = new ArrayList<>();
        String sql = "SELECT * FROM production_line WHERE line_type = ? AND active = TRUE ORDER BY code";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, type);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                lines.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding production lines by type", e);
        }
        return lines;
    }

    public ProductionLine save(ProductionLine line) {
        if (line.getId() == null) {
            return insert(line);
        } else {
            return update(line);
        }
    }

    private ProductionLine insert(ProductionLine line) {
        String sql = "INSERT INTO production_line (code, name, line_type, description, capacity_per_hour, active) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, line.getCode());
            stmt.setString(2, line.getName());
            stmt.setString(3, line.getLineType().name());
            stmt.setString(4, line.getDescription());
            stmt.setBigDecimal(5, line.getCapacityPerHour());
            stmt.setBoolean(6, line.isActive());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                line.setId(rs.getLong(1));
            }

            return line;

        } catch (SQLException e) {
            logger.error("Error inserting production line", e);
            return null;
        }
    }

    private ProductionLine update(ProductionLine line) {
        String sql = "UPDATE production_line SET name = ?, line_type = ?, description = ?, " +
                "capacity_per_hour = ?, active = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, line.getName());
            stmt.setString(2, line.getLineType().name());
            stmt.setString(3, line.getDescription());
            stmt.setBigDecimal(4, line.getCapacityPerHour());
            stmt.setBoolean(5, line.isActive());
            stmt.setLong(6, line.getId());

            stmt.executeUpdate();
            return line;

        } catch (SQLException e) {
            logger.error("Error updating production line", e);
            return null;
        }
    }

    private ProductionLine mapResultSet(ResultSet rs) throws SQLException {
        ProductionLine line = new ProductionLine();
        line.setId(rs.getLong("id"));
        line.setCode(rs.getString("code"));
        line.setName(rs.getString("name"));
        line.setLineType(ProductionLine.LineType.valueOf(rs.getString("line_type")));
        line.setDescription(rs.getString("description"));
        line.setCapacityPerHour(rs.getBigDecimal("capacity_per_hour"));
        line.setActive(rs.getBoolean("active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            line.setCreatedAt(createdAt.toLocalDateTime());
        }

        return line;
    }

    public List<String> findAllNames() {
        List<String> names = new ArrayList<>();
        String sql = "SELECT id, code, name FROM production_line WHERE active = TRUE ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                names.add(rs.getInt("id") + " - " + rs.getString("code") + " - " + rs.getString("name"));
            }
        } catch (SQLException e) {
            logger.error("Error finding production line names", e);
        }
        return names;
    }
}