package com.giplait.inventory.infrastructure.persistence.dao;

import com.giplait.inventory.domain.model.GoodsReception;
import com.giplait.inventory.domain.model.GoodsReceptionLine;
import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GoodsReceptionDAO {

    private static final Logger logger = LoggerFactory.getLogger(GoodsReceptionDAO.class);

    private String generateReceptionNumber() {
        return "GR-" + System.currentTimeMillis();
    }

    public GoodsReception save(GoodsReception reception) {
        String sql = "INSERT INTO goods_reception (reception_number, reception_type, supplier_id, " +
                "delivery_note_number, invoice_number, vehicle_plate, driver_name, " +
                "status, received_by, has_certificate, certificate_number, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (reception.getReceptionNumber() == null) {
                reception.setReceptionNumber(generateReceptionNumber());
            }

            stmt.setString(1, reception.getReceptionNumber());
            stmt.setString(2, reception.getReceptionType().name());
            stmt.setLong(3, reception.getSupplierId());
            stmt.setString(4, reception.getDeliveryNoteNumber());
            stmt.setString(5, reception.getInvoiceNumber());
            stmt.setString(6, reception.getVehiclePlate());
            stmt.setString(7, reception.getDriverName());
            stmt.setString(8, reception.getStatus().name());
            stmt.setInt(9, reception.getReceivedBy());
            stmt.setBoolean(10, reception.getHasCertificate() != null ? reception.getHasCertificate() : false);
            stmt.setString(11, reception.getCertificateNumber());
            stmt.setString(12, reception.getNotes());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                reception.setId(rs.getLong(1));
            }

            // Save lines
            if (reception.getLines() != null) {
                for (GoodsReceptionLine line : reception.getLines()) {
                    line.setReceptionId(reception.getId());
                    saveLine(line);
                }
            }

            logger.info("✅ Goods reception saved: {}", reception.getReceptionNumber());
            return reception;

        } catch (SQLException e) {
            logger.error("❌ Error saving goods reception", e);
            return null;
        }
    }

    private void saveLine(GoodsReceptionLine line) throws SQLException {
        String sql = "INSERT INTO goods_reception_line (reception_id, line_number, product_id, " +
                "product_sku, product_name, product_category, unit, quantity_declared, " +
                "quantity_received, batch_number, expiry_date, manufacturing_date, " +
                "item_condition, line_status, unit_price, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, line.getReceptionId());
            stmt.setInt(2, line.getLineNumber());

            if (line.getProductId() != null) {
                stmt.setLong(3, line.getProductId());
            } else {
                stmt.setNull(3, Types.BIGINT);
            }

            stmt.setString(4, line.getProductSku());
            stmt.setString(5, line.getProductName());
            stmt.setString(6, line.getProductCategory().name());
            stmt.setString(7, line.getUnit());
            stmt.setBigDecimal(8, line.getQuantityDeclared());
            stmt.setBigDecimal(9, line.getQuantityReceived());
            stmt.setString(10, line.getBatchNumber());
            stmt.setDate(11, line.getExpiryDate() != null ? Date.valueOf(line.getExpiryDate()) : null);
            stmt.setDate(12, line.getManufacturingDate() != null ? Date.valueOf(line.getManufacturingDate()) : null);
            stmt.setString(13, line.getCondition().name());
            stmt.setString(14, line.getStatus().name());
            stmt.setBigDecimal(15, line.getUnitPrice());
            stmt.setString(16, line.getNotes());

            stmt.executeUpdate();
        }
    }

    public List<GoodsReception> findByStatus(GoodsReception.Status status) {
        List<GoodsReception> receptions = new ArrayList<>();
        String sql = "SELECT gr.*, s.name as supplier_name, u.full_name as received_by_name " +
                "FROM goods_reception gr " +
                "LEFT JOIN supplier s ON gr.supplier_id = s.id " +
                "LEFT JOIN utilisateur u ON gr.received_by = u.id " +
                "WHERE gr.status = ? ORDER BY gr.reception_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                receptions.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding receptions by status", e);
        }
        return receptions;
    }

    public List<GoodsReception> findAll() {
        List<GoodsReception> receptions = new ArrayList<>();
        String sql = "SELECT gr.*, s.name as supplier_name, u.full_name as received_by_name " +
                "FROM goods_reception gr " +
                "LEFT JOIN supplier s ON gr.supplier_id = s.id " +
                "LEFT JOIN utilisateur u ON gr.received_by = u.id " +
                "ORDER BY gr.reception_date DESC LIMIT 100";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                receptions.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding all receptions", e);
        }
        return receptions;
    }

    public Optional<GoodsReception> findById(Long id) {
        String sql = "SELECT gr.*, s.name as supplier_name, u.full_name as received_by_name " +
                "FROM goods_reception gr " +
                "LEFT JOIN supplier s ON gr.supplier_id = s.id " +
                "LEFT JOIN utilisateur u ON gr.received_by = u.id " +
                "WHERE gr.id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                GoodsReception reception = mapResultSet(rs);
                reception.setLines(findLinesByReceptionId(id));
                return Optional.of(reception);
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding reception by id", e);
        }
        return Optional.empty();
    }

    private List<GoodsReceptionLine> findLinesByReceptionId(Long receptionId) {
        List<GoodsReceptionLine> lines = new ArrayList<>();
        String sql = "SELECT * FROM goods_reception_line WHERE reception_id = ? ORDER BY line_number";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, receptionId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                lines.add(mapLineResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding lines", e);
        }
        return lines;
    }

    public void updateLineValidation(GoodsReceptionLine line) {
        String sql = "UPDATE goods_reception_line SET quantity_accepted = ?, quantity_rejected = ?, " +
                "line_status = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, line.getQuantityAccepted());
            stmt.setBigDecimal(2, line.getQuantityRejected());
            stmt.setString(3, line.getStatus().name());
            stmt.setLong(4, line.getId());

            stmt.executeUpdate();
            logger.info("✅ Line {} validated: accepted={}, rejected={}",
                    line.getId(), line.getQuantityAccepted(), line.getQuantityRejected());

        } catch (SQLException e) {
            logger.error("❌ Error updating line validation", e);
        }
    }

    public void updateStatus(GoodsReception reception) {
        String sql = "UPDATE goods_reception SET status = ?, validated_by = ?, validated_at = ?, " +
                "rejection_reason = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, reception.getStatus().name());
            stmt.setInt(2, reception.getValidatedBy());
            stmt.setTimestamp(3, Timestamp.valueOf(reception.getValidatedAt()));
            stmt.setString(4, reception.getRejectionReason());
            stmt.setLong(5, reception.getId());

            stmt.executeUpdate();
            logger.info("✅ Reception {} status updated to {}", reception.getId(), reception.getStatus());

        } catch (SQLException e) {
            logger.error("❌ Error updating reception status", e);
        }
    }

    private GoodsReception mapResultSet(ResultSet rs) throws SQLException {
        GoodsReception gr = new GoodsReception();
        gr.setId(rs.getLong("id"));
        gr.setReceptionNumber(rs.getString("reception_number"));
        gr.setReceptionType(GoodsReception.ReceptionType.valueOf(rs.getString("reception_type")));
        gr.setSupplierId(rs.getLong("supplier_id"));
        gr.setSupplierName(rs.getString("supplier_name"));
        gr.setReceptionDate(rs.getTimestamp("reception_date").toLocalDateTime());
        gr.setDeliveryNoteNumber(rs.getString("delivery_note_number"));
        gr.setInvoiceNumber(rs.getString("invoice_number"));
        gr.setVehiclePlate(rs.getString("vehicle_plate"));
        gr.setDriverName(rs.getString("driver_name"));
        gr.setStatus(GoodsReception.Status.valueOf(rs.getString("status")));
        gr.setReceivedBy(rs.getInt("received_by"));
        gr.setReceivedByName(rs.getString("received_by_name"));
        gr.setValidatedBy(rs.getObject("validated_by") != null ? rs.getInt("validated_by") : null);

        Timestamp ts = rs.getTimestamp("validated_at");
        if (ts != null) gr.setValidatedAt(ts.toLocalDateTime());

        gr.setHasCertificate(rs.getBoolean("has_certificate"));
        gr.setCertificateNumber(rs.getString("certificate_number"));
        gr.setNotes(rs.getString("notes"));
        gr.setRejectionReason(rs.getString("rejection_reason"));
        gr.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

        ts = rs.getTimestamp("updated_at");
        if (ts != null) gr.setUpdatedAt(ts.toLocalDateTime());

        return gr;
    }

    private GoodsReceptionLine mapLineResultSet(ResultSet rs) throws SQLException {
        GoodsReceptionLine line = new GoodsReceptionLine();
        line.setId(rs.getLong("id"));
        line.setReceptionId(rs.getLong("reception_id"));
        line.setLineNumber(rs.getInt("line_number"));
        line.setProductId(rs.getObject("product_id") != null ? rs.getLong("product_id") : null);
        line.setProductSku(rs.getString("product_sku"));
        line.setProductName(rs.getString("product_name"));
        line.setProductCategory(GoodsReceptionLine.ProductCategory.valueOf(rs.getString("product_category")));
        line.setUnit(rs.getString("unit"));
        line.setQuantityDeclared(rs.getBigDecimal("quantity_declared"));
        line.setQuantityReceived(rs.getBigDecimal("quantity_received"));
        line.setQuantityAccepted(rs.getBigDecimal("quantity_accepted"));
        line.setQuantityRejected(rs.getBigDecimal("quantity_rejected"));
        line.setBatchNumber(rs.getString("batch_number"));

        Date expDate = rs.getDate("expiry_date");
        if (expDate != null) line.setExpiryDate(expDate.toLocalDate());

        Date mfgDate = rs.getDate("manufacturing_date");
        if (mfgDate != null) line.setManufacturingDate(mfgDate.toLocalDate());

        line.setCondition(GoodsReceptionLine.Condition.valueOf(rs.getString("item_condition")));
        line.setStatus(GoodsReceptionLine.LineStatus.valueOf(rs.getString("line_status")));
        line.setUnitPrice(rs.getBigDecimal("unit_price"));
        line.setNotes(rs.getString("notes"));

        return line;
    }
}