package com.giplait.inventory.infrastructure.persistence.dao;

import com.giplait.inventory.domain.model.Supplier;
import com.giplait.inventory.domain.repository.SupplierRepository;
import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import com.giplait.inventory.infrastructure.persistence.mapper.SupplierRowMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SupplierDAO implements SupplierRepository {

    private static final Logger logger = LoggerFactory.getLogger(SupplierDAO.class);

    @Override
    public Supplier save(Supplier supplier) {
        if (supplier.getId() == null) {
            return insert(supplier);
        } else {
            return update(supplier);
        }
    }

    private Supplier insert(Supplier supplier) {
        String sql = "INSERT INTO supplier (code, name, contact_person, phone, email, address, city, country, " +
                "tax_number, payment_terms, lead_time_days, active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, supplier.getCode());
            stmt.setString(2, supplier.getName());
            stmt.setString(3, supplier.getContactPerson());
            stmt.setString(4, supplier.getPhone());
            stmt.setString(5, supplier.getEmail());
            stmt.setString(6, supplier.getAddress());
            stmt.setString(7, supplier.getCity());
            stmt.setString(8, supplier.getCountry());
            stmt.setString(9, supplier.getTaxNumber());
            stmt.setString(10, supplier.getPaymentTerms());
            stmt.setInt(11, supplier.getLeadTimeDays());
            stmt.setBoolean(12, supplier.isActive());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    supplier.setId(generatedKeys.getLong(1));
                }
                return supplier;
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de l'insertion du fournisseur", e);
        }
        return null;
    }

    private Supplier update(Supplier supplier) {
        String sql = "UPDATE supplier SET name = ?, contact_person = ?, phone = ?, email = ?, address = ?, " +
                "city = ?, country = ?, tax_number = ?, payment_terms = ?, lead_time_days = ?, active = ? " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, supplier.getName());
            stmt.setString(2, supplier.getContactPerson());
            stmt.setString(3, supplier.getPhone());
            stmt.setString(4, supplier.getEmail());
            stmt.setString(5, supplier.getAddress());
            stmt.setString(6, supplier.getCity());
            stmt.setString(7, supplier.getCountry());
            stmt.setString(8, supplier.getTaxNumber());
            stmt.setString(9, supplier.getPaymentTerms());
            stmt.setInt(10, supplier.getLeadTimeDays());
            stmt.setBoolean(11, supplier.isActive());
            stmt.setLong(12, supplier.getId());

            stmt.executeUpdate();
            return supplier;

        } catch (SQLException e) {
            logger.error("Erreur lors de la mise à jour du fournisseur", e);
            return null;
        }
    }

    @Override
    public Optional<Supplier> findById(Long id) {
        String sql = "SELECT * FROM supplier WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(SupplierRowMapper.map(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la recherche par ID", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Supplier> findByCode(String code) {
        String sql = "SELECT * FROM supplier WHERE code = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(SupplierRowMapper.map(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la recherche par code", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Supplier> findAll() {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM supplier ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                suppliers.add(SupplierRowMapper.map(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la récupération des fournisseurs", e);
        }
        return suppliers;
    }

    @Override
    public List<Supplier> findAllActive() {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM supplier WHERE active = TRUE ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                suppliers.add(SupplierRowMapper.map(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la récupération des fournisseurs actifs", e);
        }
        return suppliers;
    }

    @Override
    public List<Supplier> findByName(String name) {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM supplier WHERE name LIKE ? AND active = TRUE ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + name + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                suppliers.add(SupplierRowMapper.map(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la recherche par nom", e);
        }
        return suppliers;
    }

    @Override
    public void delete(Long id) {
        String sql = "UPDATE supplier SET active = FALSE WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            logger.error("Erreur lors de la suppression du fournisseur", e);
        }
    }

    @Override
    public boolean existsByCode(String code) {
        String sql = "SELECT COUNT(*) FROM supplier WHERE code = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la vérification d'existence", e);
        }
        return false;
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM supplier";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            logger.error("Erreur lors du comptage", e);
        }
        return 0;
    }

    public List<String> findAllNames() {
        List<String> suppliers = new ArrayList<>();
        String sql = "SELECT id, code, name FROM supplier WHERE active = TRUE ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                suppliers.add(rs.getInt("id") + " - " + rs.getString("code") + " - " + rs.getString("name"));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la récupération des fournisseurs", e);
            e.printStackTrace();
        }
        return suppliers;
    }}