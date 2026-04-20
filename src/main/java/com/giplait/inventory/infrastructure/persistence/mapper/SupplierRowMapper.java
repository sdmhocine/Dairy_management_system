package com.giplait.inventory.infrastructure.persistence.mapper;

import com.giplait.inventory.domain.model.Supplier;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class SupplierRowMapper {

    public static Supplier map(ResultSet rs) throws SQLException {
        Supplier supplier = new Supplier();
        supplier.setId(rs.getLong("id"));
        supplier.setCode(rs.getString("code"));
        supplier.setName(rs.getString("name"));
        supplier.setContactPerson(rs.getString("contact_person"));
        supplier.setPhone(rs.getString("phone"));
        supplier.setEmail(rs.getString("email"));
        supplier.setAddress(rs.getString("address"));
        supplier.setCity(rs.getString("city"));
        supplier.setCountry(rs.getString("country"));
        supplier.setTaxNumber(rs.getString("tax_number"));
        supplier.setPaymentTerms(rs.getString("payment_terms"));
        supplier.setLeadTimeDays(rs.getInt("lead_time_days"));
        supplier.setActive(rs.getBoolean("active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) supplier.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) supplier.setUpdatedAt(updatedAt.toLocalDateTime());

        return supplier;
    }
}