package com.giplait.inventory.infrastructure.persistence.dao;

import com.giplait.inventory.domain.model.FinishedProduct;
import com.giplait.inventory.domain.valueobject.Money;
import com.giplait.inventory.domain.valueobject.Quantity;
import com.giplait.inventory.domain.valueobject.SKU;
import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FinishedProductDAO {

    private static final Logger logger = LoggerFactory.getLogger(FinishedProductDAO.class);

    public FinishedProduct save(FinishedProduct product) {
        if (product.getId() == null) {
            return insert(product);
        } else {
            return update(product);
        }
    }

    private FinishedProduct insert(FinishedProduct product) {
        String sql = "INSERT INTO finished_product (sku, name, description, category, unit, " +
                "current_stock, min_stock, max_stock, unit_production_cost, unit_selling_price, " +
                "tva_rate, packaging_type, packaging_size, units_per_pack, shelf_life_days, " +
                "storage_temperature, production_line_id, active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, product.getSku().getValue());
            stmt.setString(2, product.getName());
            stmt.setString(3, product.getDescription());
            stmt.setString(4, product.getCategory().name());
            stmt.setString(5, product.getCurrentStock().getUnit().getCode());
            stmt.setBigDecimal(6, product.getCurrentStock().getValue());
            stmt.setBigDecimal(7, product.getMinStock().getValue());
            stmt.setBigDecimal(8, product.getMaxStock() != null ? product.getMaxStock().getValue() : null);
            stmt.setBigDecimal(9, product.getUnitProductionCost() != null ?
                    product.getUnitProductionCost().getAmount() : null);
            stmt.setBigDecimal(10, product.getUnitSellingPrice() != null ?
                    product.getUnitSellingPrice().getAmount() : null);
            stmt.setBigDecimal(11, product.getTvaRate());
            stmt.setString(12, product.getPackagingType());
            stmt.setString(13, product.getPackagingSize());
            stmt.setObject(14, product.getUnitsPerPack());
            stmt.setObject(15, product.getShelfLifeDays());
            stmt.setString(16, product.getStorageTemperature());

            if (product.getProductionLineId() != null) {
                stmt.setLong(17, product.getProductionLineId());
            } else {
                stmt.setNull(17, Types.BIGINT);
            }

            stmt.setBoolean(18, product.isActive());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                product.setId(rs.getLong(1));
            }

            logger.info("✅ Finished product created: {}", product.getSku());
            return product;

        } catch (SQLException e) {
            logger.error("❌ Error creating finished product", e);
            return null;
        }
    }

    private FinishedProduct update(FinishedProduct product) {
        String sql = "UPDATE finished_product SET name = ?, description = ?, category = ?, " +
                "current_stock = ?, min_stock = ?, max_stock = ?, unit_production_cost = ?, " +
                "unit_selling_price = ?, tva_rate = ?, packaging_type = ?, packaging_size = ?, " +
                "units_per_pack = ?, shelf_life_days = ?, storage_temperature = ?, " +
                "production_line_id = ?, active = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setString(3, product.getCategory().name());
            stmt.setBigDecimal(4, product.getCurrentStock().getValue());
            stmt.setBigDecimal(5, product.getMinStock().getValue());
            stmt.setBigDecimal(6, product.getMaxStock() != null ? product.getMaxStock().getValue() : null);
            stmt.setBigDecimal(7, product.getUnitProductionCost() != null ?
                    product.getUnitProductionCost().getAmount() : null);
            stmt.setBigDecimal(8, product.getUnitSellingPrice() != null ?
                    product.getUnitSellingPrice().getAmount() : null);
            stmt.setBigDecimal(9, product.getTvaRate());
            stmt.setString(10, product.getPackagingType());
            stmt.setString(11, product.getPackagingSize());
            stmt.setObject(12, product.getUnitsPerPack());
            stmt.setObject(13, product.getShelfLifeDays());
            stmt.setString(14, product.getStorageTemperature());

            if (product.getProductionLineId() != null) {
                stmt.setLong(15, product.getProductionLineId());
            } else {
                stmt.setNull(15, Types.BIGINT);
            }

            stmt.setBoolean(16, product.isActive());
            stmt.setLong(17, product.getId());

            stmt.executeUpdate();

            logger.info("✅ Finished product updated: {}", product.getSku());
            return product;

        } catch (SQLException e) {
            logger.error("❌ Error updating finished product", e);
            return null;
        }
    }

    public Optional<FinishedProduct> findById(Long id) {
        String sql = "SELECT fp.*, pl.name as production_line_name FROM finished_product fp " +
                "LEFT JOIN production_line pl ON fp.production_line_id = pl.id WHERE fp.id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding finished product by id", e);
        }
        return Optional.empty();
    }

    public List<FinishedProduct> findAll() {
        List<FinishedProduct> products = new ArrayList<>();
        String sql = "SELECT fp.*, pl.name as production_line_name FROM finished_product fp " +
                "LEFT JOIN production_line pl ON fp.production_line_id = pl.id ORDER BY fp.name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                products.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding all finished products", e);
        }
        return products;
    }

    public List<FinishedProduct> findAllActive() {
        List<FinishedProduct> products = new ArrayList<>();
        String sql = "SELECT fp.*, pl.name as production_line_name FROM finished_product fp " +
                "LEFT JOIN production_line pl ON fp.production_line_id = pl.id " +
                "WHERE fp.active = TRUE ORDER BY fp.name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                products.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding active finished products", e);
        }
        return products;
    }

    public List<FinishedProduct> findByCategory(FinishedProduct.FinishedProductCategory category) {
        List<FinishedProduct> products = new ArrayList<>();
        String sql = "SELECT fp.*, pl.name as production_line_name FROM finished_product fp " +
                "LEFT JOIN production_line pl ON fp.production_line_id = pl.id " +
                "WHERE fp.category = ? AND fp.active = TRUE ORDER BY fp.name";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, category.name());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                products.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Error finding finished products by category", e);
        }
        return products;
    }

    public boolean existsBySku(SKU sku) {
        String sql = "SELECT COUNT(*) FROM finished_product WHERE sku = ?";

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

    private FinishedProduct mapResultSet(ResultSet rs) throws SQLException {
        SKU sku = new SKU(rs.getString("sku"));
        String name = rs.getString("name");
        FinishedProduct.FinishedProductCategory category =
                FinishedProduct.FinishedProductCategory.valueOf(rs.getString("category"));

        Quantity.Unit unit = mapUnit(rs.getString("unit"));
        Quantity currentStock = new Quantity(rs.getBigDecimal("current_stock"), unit);

        FinishedProduct product = new FinishedProduct(sku, name, category, currentStock);
        product.setId(rs.getLong("id"));
        product.setDescription(rs.getString("description"));
        product.setMinStock(new Quantity(rs.getBigDecimal("min_stock"), unit));

        BigDecimal maxStock = rs.getBigDecimal("max_stock");
        if (maxStock != null) {
            product.setMaxStock(new Quantity(maxStock, unit));
        }

        BigDecimal productionCost = rs.getBigDecimal("unit_production_cost");
        if (productionCost != null) {
            product.setUnitProductionCost(Money.DZD(productionCost));
        }

        BigDecimal sellingPrice = rs.getBigDecimal("unit_selling_price");
        if (sellingPrice != null) {
            product.setUnitSellingPrice(Money.DZD(sellingPrice));
        }

        product.setTvaRate(rs.getBigDecimal("tva_rate"));
        product.setPackagingType(rs.getString("packaging_type"));
        product.setPackagingSize(rs.getString("packaging_size"));
        product.setUnitsPerPack(rs.getObject("units_per_pack") != null ? rs.getInt("units_per_pack") : null);
        product.setShelfLifeDays(rs.getObject("shelf_life_days") != null ? rs.getInt("shelf_life_days") : null);
        product.setStorageTemperature(rs.getString("storage_temperature"));

        product.setProductionLineId(rs.getObject("production_line_id") != null ?
                rs.getLong("production_line_id") : null);
        product.setProductionLineName(rs.getString("production_line_name"));

        product.setActive(rs.getBoolean("active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) product.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) product.setUpdatedAt(updatedAt.toLocalDateTime());

        return product;
    }

    private Quantity.Unit mapUnit(String unitCode) {
        return switch (unitCode) {
            case "L" -> Quantity.Unit.LITER;
            case "KG" -> Quantity.Unit.KILOGRAM;
            case "PC", "UNITE", "CARTON", "PALETTE" -> Quantity.Unit.PIECE;
            default -> Quantity.Unit.UNIT;
        };
    }
}