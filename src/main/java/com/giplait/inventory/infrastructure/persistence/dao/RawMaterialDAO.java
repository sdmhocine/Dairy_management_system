package com.giplait.inventory.infrastructure.persistence.dao;

import com.giplait.inventory.domain.model.RawMaterial;
import com.giplait.inventory.domain.valueobject.Money;
import com.giplait.inventory.domain.valueobject.Quantity;
import com.giplait.inventory.domain.valueobject.SKU;
import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RawMaterialDAO {

    private static final Logger logger = LoggerFactory.getLogger(RawMaterialDAO.class);

    public RawMaterial save(RawMaterial material) {
        if (material.getId() == null) {
            return insert(material);
        } else {
            return update(material);
        }
    }

    private RawMaterial insert(RawMaterial material) {
        String sql = "INSERT INTO raw_material (sku, name, description, category, unit, " +
                "current_stock, min_stock, max_stock, unit_purchase_price, " +
                "default_supplier_id, lead_time_days, storage_location, storage_conditions, " +
                "requires_lab_analysis, is_perishable, current_batch_number, current_batch_expiry, active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, material.getSku().getValue());
            stmt.setString(2, material.getName());
            stmt.setString(3, material.getDescription());
            stmt.setString(4, material.getCategory().name());
            stmt.setString(5, material.getCurrentStock().getUnit().getCode());
            stmt.setBigDecimal(6, material.getCurrentStock().getValue());
            stmt.setBigDecimal(7, material.getMinStock().getValue());
            stmt.setBigDecimal(8, material.getMaxStock() != null ? material.getMaxStock().getValue() : null);
            stmt.setBigDecimal(9, material.getUnitPurchasePrice() != null ?
                    material.getUnitPurchasePrice().getAmount() : null);

            if (material.getDefaultSupplierId() != null) {
                stmt.setLong(10, material.getDefaultSupplierId());
            } else {
                stmt.setNull(10, Types.BIGINT);
            }

            stmt.setObject(11, material.getLeadTimeDays());
            stmt.setString(12, material.getStorageLocation());
            stmt.setString(13, material.getStorageConditions());
            stmt.setBoolean(14, material.isRequiresLabAnalysis());
            stmt.setBoolean(15, material.isPerishable());
            stmt.setString(16, material.getCurrentBatchNumber());
            stmt.setDate(17, material.getCurrentBatchExpiry() != null ?
                    Date.valueOf(material.getCurrentBatchExpiry()) : null);
            stmt.setBoolean(18, material.isActive());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                material.setId(rs.getLong(1));
            }

            logger.info("✅ Raw material created: {}", material.getSku());
            return material;

        } catch (SQLException e) {
            logger.error("❌ Error creating raw material", e);
            return null;
        }
    }

    private RawMaterial update(RawMaterial material) {
        String sql = "UPDATE raw_material SET name = ?, description = ?, category = ?, " +
                "current_stock = ?, min_stock = ?, max_stock = ?, unit_purchase_price = ?, " +
                "default_supplier_id = ?, lead_time_days = ?, storage_location = ?, " +
                "storage_conditions = ?, requires_lab_analysis = ?, is_perishable = ?, " +
                "current_batch_number = ?, current_batch_expiry = ?, active = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, material.getName());
            stmt.setString(2, material.getDescription());
            stmt.setString(3, material.getCategory().name());
            stmt.setBigDecimal(4, material.getCurrentStock().getValue());
            stmt.setBigDecimal(5, material.getMinStock().getValue());
            stmt.setBigDecimal(6, material.getMaxStock() != null ? material.getMaxStock().getValue() : null);
            stmt.setBigDecimal(7, material.getUnitPurchasePrice() != null ?
                    material.getUnitPurchasePrice().getAmount() : null);

            if (material.getDefaultSupplierId() != null) {
                stmt.setLong(8, material.getDefaultSupplierId());
            } else {
                stmt.setNull(8, Types.BIGINT);
            }

            stmt.setObject(9, material.getLeadTimeDays());
            stmt.setString(10, material.getStorageLocation());
            stmt.setString(11, material.getStorageConditions());
            stmt.setBoolean(12, material.isRequiresLabAnalysis());
            stmt.setBoolean(13, material.isPerishable());
            stmt.setString(14, material.getCurrentBatchNumber());
            stmt.setDate(15, material.getCurrentBatchExpiry() != null ?
                    Date.valueOf(material.getCurrentBatchExpiry()) : null);
            stmt.setBoolean(16, material.isActive());
            stmt.setLong(17, material.getId());

            stmt.executeUpdate();

            logger.info("✅ Raw material updated: {}", material.getSku());
            return material;

        } catch (SQLException e) {
            logger.error("❌ Error updating raw material", e);
            return null;
        }
    }

    public Optional<RawMaterial> findById(Long id) {
        String sql = "SELECT * FROM raw_material WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding raw material by id", e);
        }
        return Optional.empty();
    }

    public Optional<RawMaterial> findBySku(SKU sku) {
        String sql = "SELECT * FROM raw_material WHERE sku = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sku.getValue());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding raw material by sku", e);
        }
        return Optional.empty();
    }

    public List<RawMaterial> findAll() {
        List<RawMaterial> materials = new ArrayList<>();
        String sql = "SELECT * FROM raw_material ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                materials.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding all raw materials", e);
        }
        return materials;
    }

    public List<RawMaterial> findAllActive() {
        List<RawMaterial> materials = new ArrayList<>();
        String sql = "SELECT * FROM raw_material WHERE active = TRUE ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                materials.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding active raw materials", e);
        }
        return materials;
    }

    public List<RawMaterial> findLowStock() {
        List<RawMaterial> materials = new ArrayList<>();
        String sql = "SELECT * FROM raw_material WHERE current_stock <= min_stock AND active = TRUE ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                materials.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding low stock raw materials", e);
        }
        return materials;
    }

    public List<RawMaterial> findByCategory(RawMaterial.RawMaterialCategory category) {
        List<RawMaterial> materials = new ArrayList<>();
        String sql = "SELECT * FROM raw_material WHERE category = ? AND active = TRUE ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category.name());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                materials.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding raw materials by category", e);
        }
        return materials;
    }

    public boolean existsBySku(SKU sku) {
        String sql = "SELECT COUNT(*) FROM raw_material WHERE sku = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sku.getValue());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("❌ Error checking sku existence", e);
        }
        return false;
    }

    private RawMaterial mapResultSet(ResultSet rs) throws SQLException {
        SKU sku = new SKU(rs.getString("sku"));
        String name = rs.getString("name");
        RawMaterial.RawMaterialCategory category = RawMaterial.RawMaterialCategory.valueOf(rs.getString("category"));

        Quantity.Unit unit = mapUnit(rs.getString("unit"));
        Quantity currentStock = new Quantity(rs.getBigDecimal("current_stock"), unit);

        RawMaterial material = new RawMaterial(sku, name, category, currentStock);
        material.setId(rs.getLong("id"));
        material.setDescription(rs.getString("description"));
        material.setMinStock(new Quantity(rs.getBigDecimal("min_stock"), unit));

        BigDecimal maxStock = rs.getBigDecimal("max_stock");
        if (maxStock != null) {
            material.setMaxStock(new Quantity(maxStock, unit));
        }

        BigDecimal purchasePrice = rs.getBigDecimal("unit_purchase_price");
        if (purchasePrice != null) {
            material.setUnitPurchasePrice(Money.DZD(purchasePrice));
        }

        material.setDefaultSupplierId(rs.getObject("default_supplier_id") != null ?
                rs.getLong("default_supplier_id") : null);
        material.setLeadTimeDays(rs.getObject("lead_time_days") != null ?
                rs.getInt("lead_time_days") : null);
        material.setStorageLocation(rs.getString("storage_location"));
        material.setStorageConditions(rs.getString("storage_conditions"));
        material.setRequiresLabAnalysis(rs.getBoolean("requires_lab_analysis"));
        material.setPerishable(rs.getBoolean("is_perishable"));
        material.setCurrentBatchNumber(rs.getString("current_batch_number"));

        Date expiryDate = rs.getDate("current_batch_expiry");
        if (expiryDate != null) {
            material.setCurrentBatchExpiry(expiryDate.toLocalDate());
        }

        material.setActive(rs.getBoolean("active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) material.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) material.setUpdatedAt(updatedAt.toLocalDateTime());

        return material;
    }

    private Quantity.Unit mapUnit(String unitCode) {
        return switch (unitCode) {
            case "L" -> Quantity.Unit.LITER;
            case "KG" -> Quantity.Unit.KILOGRAM;
            case "PC", "UNITE" -> Quantity.Unit.PIECE;
            default -> Quantity.Unit.UNIT;
        };
    }
}