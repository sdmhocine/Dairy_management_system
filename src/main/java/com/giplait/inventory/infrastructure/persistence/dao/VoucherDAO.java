package com.giplait.inventory.infrastructure.persistence.dao;

import com.giplait.inventory.domain.model.Voucher;
import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VoucherDAO {

    private static final Logger logger = LoggerFactory.getLogger(VoucherDAO.class);

    /**
     * Save a voucher to database
     */
    private static final String TABLE_NAME = "erp_voucher";
    public Voucher save(Voucher voucher) {
        String sql = "INSERT INTO " + TABLE_NAME + " (voucher_number, voucher_type, reference_id, reference_number, " +
                "generated_date, generated_by, file_path, status, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, voucher.getVoucherNumber());
            stmt.setString(2, voucher.getVoucherType().name());
            stmt.setLong(3, voucher.getReferenceId());
            stmt.setString(4, voucher.getReferenceNumber());
            stmt.setTimestamp(5, Timestamp.valueOf(voucher.getGeneratedDate()));
            stmt.setInt(6, voucher.getGeneratedBy());
            stmt.setString(7, voucher.getFilePath());
            stmt.setString(8, voucher.getStatus().name());
            stmt.setString(9, voucher.getNotes());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    voucher.setId(rs.getLong(1));
                }
                logger.info("✅ Voucher saved: {}", voucher.getVoucherNumber());
                return voucher;
            }
        } catch (SQLException e) {
            logger.error("❌ Error saving voucher: {}", e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Update voucher status
     */
    public boolean updateStatus(Long id, Voucher.VoucherStatus status) {
        String sql = "UPDATE voucher SET status = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            stmt.setLong(2, id);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.error("❌ Error updating voucher status: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Find voucher by ID
     */
    public Optional<Voucher> findById(Long id) {
        String sql = "SELECT v.*, u.full_name as generated_by_name FROM voucher v " +
                "LEFT JOIN utilisateur u ON v.generated_by = u.id WHERE v.id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding voucher: {}", e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Find voucher by number
     */
    public Optional<Voucher> findByNumber(String voucherNumber) {
        String sql = "SELECT v.*, u.full_name as generated_by_name FROM voucher v " +
                "LEFT JOIN utilisateur u ON v.generated_by = u.id WHERE v.voucher_number = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, voucherNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding voucher by number: {}", e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Find vouchers by reference
     */
    public List<Voucher> findByReference(Long referenceId, Voucher.VoucherType type) {
        List<Voucher> vouchers = new ArrayList<>();
        String sql = "SELECT v.*, u.full_name as generated_by_name FROM voucher v " +
                "LEFT JOIN utilisateur u ON v.generated_by = u.id " +
                "WHERE v.reference_id = ? AND v.voucher_type = ? ORDER BY v.generated_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, referenceId);
            stmt.setString(2, type.name());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                vouchers.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding vouchers by reference: {}", e.getMessage());
        }
        return vouchers;
    }

    /**
     * Find all vouchers by type
     */
    public List<Voucher> findByType(Voucher.VoucherType type) {
        List<Voucher> vouchers = new ArrayList<>();
        String sql = "SELECT v.*, u.full_name as generated_by_name FROM voucher v " +
                "LEFT JOIN utilisateur u ON v.generated_by = u.id " +
                "WHERE v.voucher_type = ? ORDER BY v.generated_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, type.name());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                vouchers.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding vouchers by type: {}", e.getMessage());
        }
        return vouchers;
    }

    /**
     * Find all vouchers (limited)
     */
    public List<Voucher> findAll(int limit) {
        List<Voucher> vouchers = new ArrayList<>();
        String sql = "SELECT v.*, u.full_name as generated_by_name FROM voucher v " +
                "LEFT JOIN utilisateur u ON v.generated_by = u.id " +
                "ORDER BY v.generated_date DESC LIMIT ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                vouchers.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding all vouchers: {}", e.getMessage());
        }
        return vouchers;
    }

    /**
     * Get next sequence number for voucher number generation
     */
    public int getNextSequence(String prefix, String date) {
        String sql = "SELECT COUNT(*) FROM voucher WHERE voucher_number LIKE ?";
        String pattern = prefix + "-" + date + "-%";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pattern);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) + 1;
            }
        } catch (SQLException e) {
            logger.error("❌ Error getting next sequence: {}", e.getMessage());
        }
        return 1;
    }

    /**
     * Count vouchers by type
     */
    public long countByType(Voucher.VoucherType type) {
        String sql = "SELECT COUNT(*) FROM voucher WHERE voucher_type = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, type.name());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            logger.error("❌ Error counting vouchers: {}", e.getMessage());
        }
        return 0;
    }

    /**
     * Map ResultSet to Voucher object
     */
    private Voucher mapResultSet(ResultSet rs) throws SQLException {
        Voucher voucher = new Voucher();
        voucher.setId(rs.getLong("id"));
        voucher.setVoucherNumber(rs.getString("voucher_number"));
        voucher.setVoucherType(Voucher.VoucherType.valueOf(rs.getString("voucher_type")));
        voucher.setReferenceId(rs.getLong("reference_id"));
        voucher.setReferenceNumber(rs.getString("reference_number"));

        Timestamp ts = rs.getTimestamp("generated_date");
        if (ts != null) {
            voucher.setGeneratedDate(ts.toLocalDateTime());
        }

        voucher.setGeneratedBy(rs.getInt("generated_by"));
        voucher.setGeneratedByName(rs.getString("generated_by_name"));
        voucher.setFilePath(rs.getString("file_path"));
        voucher.setStatus(Voucher.VoucherStatus.valueOf(rs.getString("status")));
        voucher.setNotes(rs.getString("notes"));

        ts = rs.getTimestamp("created_at");
        if (ts != null) {
            voucher.setCreatedAt(ts.toLocalDateTime());
        }

        return voucher;
    }
}