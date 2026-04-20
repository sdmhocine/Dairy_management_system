package com.giplait.inventory.infrastructure.persistence.mapper;

import com.giplait.inventory.domain.model.Client;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class ClientRowMapper {

    public static Client map(ResultSet rs) throws SQLException {
        Client client = new Client();
        client.setId(rs.getLong("id"));
        client.setCode(rs.getString("code"));
        client.setName(rs.getString("name"));
        client.setContactPerson(rs.getString("contact_person"));
        client.setPhone(rs.getString("phone"));
        client.setEmail(rs.getString("email"));
        client.setAddress(rs.getString("address"));
        client.setCity(rs.getString("city"));
        client.setZipCode(rs.getString("zip_code"));
        client.setCountry(rs.getString("country"));
        client.setTaxNumber(rs.getString("tax_number"));
        client.setPaymentTerms(rs.getString("payment_terms"));
        client.setCreditLimit(rs.getBigDecimal("credit_limit"));
        client.setActive(rs.getBoolean("active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) client.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) client.setUpdatedAt(updatedAt.toLocalDateTime());

        return client;
    }
}