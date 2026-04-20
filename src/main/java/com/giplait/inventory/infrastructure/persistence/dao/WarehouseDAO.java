package com.giplait.inventory.infrastructure.persistence.dao;

import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WarehouseDAO {

    public List<String> findAllNames() {
        List<String> warehouses = new ArrayList<>();
        String sql = "SELECT id, code, name FROM warehouse WHERE active = TRUE ORDER BY name";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                warehouses.add(rs.getInt("id") + " - " + rs.getString("code") + " - " + rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return warehouses;
    }
}