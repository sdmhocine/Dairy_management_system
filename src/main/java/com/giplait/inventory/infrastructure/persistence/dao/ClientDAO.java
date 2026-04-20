package com.giplait.inventory.infrastructure.persistence.dao;

import com.giplait.inventory.domain.model.Client;
import com.giplait.inventory.domain.repository.ClientRepository;
import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import com.giplait.inventory.infrastructure.persistence.mapper.ClientRowMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDAO implements ClientRepository {

    private static final Logger logger = LoggerFactory.getLogger(ClientDAO.class);

    @Override
    public Client save(Client client) {
        if (client.getId() == null) {
            return insert(client);
        } else {
            return update(client);
        }
    }

    private Client insert(Client client) {
        String sql = "INSERT INTO client (code, name, contact_person, phone, email, address, city, zip_code, " +
                "country, tax_number, payment_terms, credit_limit, active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, client.getCode());
            stmt.setString(2, client.getName());
            stmt.setString(3, client.getContactPerson());
            stmt.setString(4, client.getPhone());
            stmt.setString(5, client.getEmail());
            stmt.setString(6, client.getAddress());
            stmt.setString(7, client.getCity());
            stmt.setString(8, client.getZipCode());
            stmt.setString(9, client.getCountry());
            stmt.setString(10, client.getTaxNumber());
            stmt.setString(11, client.getPaymentTerms());
            stmt.setBigDecimal(12, client.getCreditLimit());
            stmt.setBoolean(13, client.isActive());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    client.setId(generatedKeys.getLong(1));
                }
                return client;
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de l'insertion du client", e);
        }
        return null;
    }

    private Client update(Client client) {
        String sql = "UPDATE client SET name = ?, contact_person = ?, phone = ?, email = ?, address = ?, " +
                "city = ?, zip_code = ?, country = ?, tax_number = ?, payment_terms = ?, credit_limit = ?, active = ? " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, client.getName());
            stmt.setString(2, client.getContactPerson());
            stmt.setString(3, client.getPhone());
            stmt.setString(4, client.getEmail());
            stmt.setString(5, client.getAddress());
            stmt.setString(6, client.getCity());
            stmt.setString(7, client.getZipCode());
            stmt.setString(8, client.getCountry());
            stmt.setString(9, client.getTaxNumber());
            stmt.setString(10, client.getPaymentTerms());
            stmt.setBigDecimal(11, client.getCreditLimit());
            stmt.setBoolean(12, client.isActive());
            stmt.setLong(13, client.getId());

            stmt.executeUpdate();
            return client;

        } catch (SQLException e) {
            logger.error("Erreur lors de la mise à jour du client", e);
            return null;
        }
    }

    @Override
    public Optional<Client> findById(Long id) {
        String sql = "SELECT * FROM client WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(ClientRowMapper.map(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la recherche par ID", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Client> findByCode(String code) {
        String sql = "SELECT * FROM client WHERE code = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(ClientRowMapper.map(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la recherche par code", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Client> findAll() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM client ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                clients.add(ClientRowMapper.map(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la récupération des clients", e);
        }
        return clients;
    }

    @Override
    public List<Client> findAllActive() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM client WHERE active = TRUE ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                clients.add(ClientRowMapper.map(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la récupération des clients actifs", e);
        }
        return clients;
    }

    @Override
    public List<Client> findByName(String name) {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM client WHERE name LIKE ? AND active = TRUE ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + name + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                clients.add(ClientRowMapper.map(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur lors de la recherche par nom", e);
        }
        return clients;
    }

    @Override
    public void delete(Long id) {
        String sql = "UPDATE client SET active = FALSE WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            logger.error("Erreur lors de la suppression du client", e);
        }
    }

    @Override
    public boolean existsByCode(String code) {
        String sql = "SELECT COUNT(*) FROM client WHERE code = ?";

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
        String sql = "SELECT COUNT(*) FROM client";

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
}