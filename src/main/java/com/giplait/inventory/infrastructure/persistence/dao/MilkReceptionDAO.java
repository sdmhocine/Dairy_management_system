package com.giplait.inventory.infrastructure.persistence.dao;

import com.giplait.inventory.domain.model.MilkReception;
import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MilkReceptionDAO {

    private static final Logger logger = LoggerFactory.getLogger(MilkReceptionDAO.class);

    private String generateReceptionNumber() {
        return "REC-" + System.currentTimeMillis();
    }

    public MilkReception save(MilkReception reception) {
        String sql = "INSERT INTO milk_reception (reception_number, supplier_id, reception_date, " +
                "vehicle_plate, driver_name, declared_volume, measured_volume, temperature, " +
                "status, received_by, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (reception.getReceptionNumber() == null) {
                reception.setReceptionNumber(generateReceptionNumber());
            }

            stmt.setString(1, reception.getReceptionNumber());
            stmt.setLong(2, reception.getSupplierId());  // Changed to setLong
            stmt.setTimestamp(3, Timestamp.valueOf(reception.getReceptionDate()));
            stmt.setString(4, reception.getVehiclePlate());
            stmt.setString(5, reception.getDriverName());
            stmt.setBigDecimal(6, reception.getDeclaredVolume());
            stmt.setBigDecimal(7, reception.getMeasuredVolume());
            stmt.setBigDecimal(8, reception.getTemperature());
            stmt.setString(9, reception.getStatus().name());
            stmt.setInt(10, reception.getReceivedBy());
            stmt.setString(11, reception.getNotes());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    reception.setId(generatedKeys.getLong(1));
                }
                logger.info("✅ Réception créée: {}", reception.getReceptionNumber());
                return reception;
            }
        } catch (SQLException e) {
            logger.error("❌ Erreur création réception", e);
        }
        return null;
    }

    public boolean updateStatus(Long id, MilkReception.Status status, String notes) {
        String sql = "UPDATE milk_reception SET status = ?, notes = CONCAT(IFNULL(notes, ''), ?) WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            stmt.setString(2, notes != null ? "\n" + notes : "");
            stmt.setLong(3, id);

            int affectedRows = stmt.executeUpdate();
            logger.info("✅ Statut réception {} mis à jour: {}", id, status);
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.error("❌ Erreur mise à jour statut", e);
            return false;
        }
    }

    public List<MilkReception> findPendingAnalysis() {
        List<MilkReception> receptions = new ArrayList<>();
        String sql = "SELECT mr.*, s.name as supplier_name, u.full_name as received_by_name " +
                "FROM milk_reception mr " +
                "LEFT JOIN supplier s ON mr.supplier_id = s.id " +
                "LEFT JOIN utilisateur u ON mr.received_by = u.id " +
                "WHERE mr.status IN ('EN_ATTENTE', 'ECHANTILLONNE') " +
                "ORDER BY mr.reception_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                receptions.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Erreur récupération réceptions en attente", e);
        }
        return receptions;
    }

    public List<MilkReception> findAll() {
        List<MilkReception> receptions = new ArrayList<>();
        String sql = "SELECT mr.*, s.name as supplier_name, u.full_name as received_by_name " +
                "FROM milk_reception mr " +
                "LEFT JOIN supplier s ON mr.supplier_id = s.id " +
                "LEFT JOIN utilisateur u ON mr.received_by = u.id " +
                "ORDER BY mr.reception_date DESC LIMIT 100";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                receptions.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Erreur récupération réceptions", e);
        }
        return receptions;
    }

    public Optional<MilkReception> findById(Long id) {
        String sql = "SELECT mr.*, s.name as supplier_name, u.full_name as received_by_name " +
                "FROM milk_reception mr " +
                "LEFT JOIN supplier s ON mr.supplier_id = s.id " +
                "LEFT JOIN utilisateur u ON mr.received_by = u.id " +
                "WHERE mr.id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Erreur récupération réception par ID", e);
        }
        return Optional.empty();
    }

    private MilkReception mapResultSet(ResultSet rs) throws SQLException {
        MilkReception reception = new MilkReception();
        reception.setId(rs.getLong("id"));
        reception.setReceptionNumber(rs.getString("reception_number"));
        reception.setSupplierId(rs.getLong("supplier_id"));  // Changed to getLong
        reception.setSupplierName(rs.getString("supplier_name"));

        Timestamp ts = rs.getTimestamp("reception_date");
        if (ts != null) reception.setReceptionDate(ts.toLocalDateTime());

        reception.setVehiclePlate(rs.getString("vehicle_plate"));
        reception.setDriverName(rs.getString("driver_name"));
        reception.setDeclaredVolume(rs.getBigDecimal("declared_volume"));
        reception.setMeasuredVolume(rs.getBigDecimal("measured_volume"));
        reception.setTemperature(rs.getBigDecimal("temperature"));

        String statusStr = rs.getString("status");
        if (statusStr != null) reception.setStatus(MilkReception.Status.valueOf(statusStr));

        reception.setReceivedBy(rs.getInt("received_by"));
        reception.setReceivedByName(rs.getString("received_by_name"));
        reception.setNotes(rs.getString("notes"));

        ts = rs.getTimestamp("created_at");
        if (ts != null) reception.setCreatedAt(ts.toLocalDateTime());

        ts = rs.getTimestamp("updated_at");
        if (ts != null) reception.setUpdatedAt(ts.toLocalDateTime());

        return reception;
    }
}