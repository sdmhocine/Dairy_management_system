// File: src/main/java/com/giplait/inventory/infrastructure/persistence/dao/MilkAnalysisDAO.java
package com.giplait.inventory.infrastructure.persistence.dao;

import com.giplait.inventory.domain.model.MilkAnalysis;
import com.giplait.inventory.infrastructure.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MilkAnalysisDAO {

    private static final Logger logger = LoggerFactory.getLogger(MilkAnalysisDAO.class);

    private String generateAnalysisNumber() {
        return "ANA-" + System.currentTimeMillis();
    }

    /**
     * Enregistre une analyse de laboratoire
     */
    public MilkAnalysis save(MilkAnalysis analysis) {
        String sql = "INSERT INTO milk_analysis (reception_id, analysis_number, analysis_date, " +
                "fat_content, protein_content, acidity, density, antibiotics, ph, " +
                "is_compliant, rejection_reason, analyzed_by, validated_by, validated_at, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (analysis.getAnalysisNumber() == null) {
                analysis.setAnalysisNumber(generateAnalysisNumber());
            }

            stmt.setLong(1, analysis.getReceptionId());
            stmt.setString(2, analysis.getAnalysisNumber());
            stmt.setTimestamp(3, Timestamp.valueOf(analysis.getAnalysisDate()));
            stmt.setBigDecimal(4, analysis.getFatContent());
            stmt.setBigDecimal(5, analysis.getProteinContent());
            stmt.setBigDecimal(6, analysis.getAcidity());
            stmt.setBigDecimal(7, analysis.getDensity());
            stmt.setBoolean(8, analysis.getAntibiotics() != null ? analysis.getAntibiotics() : false);
            stmt.setBigDecimal(9, analysis.getPh());
            stmt.setBoolean(10, analysis.getIsCompliant());
            stmt.setString(11, analysis.getRejectionReason());
            stmt.setInt(12, analysis.getAnalyzedBy());

            if (analysis.getValidatedBy() != null) {
                stmt.setInt(13, analysis.getValidatedBy());
            } else {
                stmt.setNull(13, Types.INTEGER);
            }

            if (analysis.getValidatedAt() != null) {
                stmt.setTimestamp(14, Timestamp.valueOf(analysis.getValidatedAt()));
            } else {
                stmt.setNull(14, Types.TIMESTAMP);
            }

            stmt.setString(15, analysis.getNotes());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    analysis.setId(generatedKeys.getLong(1));
                }
                logger.info("✅ Analyse créée: {}", analysis.getAnalysisNumber());
                return analysis;
            }
        } catch (SQLException e) {
            logger.error("❌ Erreur création analyse", e);
        }
        return null;
    }

    /**
     * Récupère les analyses en attente de validation
     */
    public List<MilkAnalysis> findPendingValidation() {
        List<MilkAnalysis> analyses = new ArrayList<>();
        String sql = "SELECT ma.*, mr.reception_number, mr.measured_volume, s.name as supplier_name, " +
                "u.full_name as analyzed_by_name " +
                "FROM milk_analysis ma " +
                "JOIN milk_reception mr ON ma.reception_id = mr.id " +
                "LEFT JOIN supplier s ON mr.supplier_id = s.id " +
                "LEFT JOIN utilisateur u ON ma.analyzed_by = u.id " +
                "WHERE ma.validated_by IS NULL " +
                "ORDER BY ma.analysis_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                analyses.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Erreur récupération analyses en attente", e);
        }
        return analyses;
    }

    /**
     * Récupère une analyse par ID de réception
     */
    public Optional<MilkAnalysis> findByReceptionId(Long receptionId) {
        String sql = "SELECT ma.*, mr.reception_number, mr.measured_volume, s.name as supplier_name, " +
                "u.full_name as analyzed_by_name " +
                "FROM milk_analysis ma " +
                "JOIN milk_reception mr ON ma.reception_id = mr.id " +
                "LEFT JOIN supplier s ON mr.supplier_id = s.id " +
                "LEFT JOIN utilisateur u ON ma.analyzed_by = u.id " +
                "WHERE ma.reception_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, receptionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Erreur récupération analyse par réception", e);
        }
        return Optional.empty();
    }

    private MilkAnalysis mapResultSet(ResultSet rs) throws SQLException {
        MilkAnalysis analysis = new MilkAnalysis();
        analysis.setId(rs.getLong("id"));
        analysis.setReceptionId(rs.getLong("reception_id"));
        analysis.setAnalysisNumber(rs.getString("analysis_number"));

        Timestamp ts = rs.getTimestamp("analysis_date");
        if (ts != null) analysis.setAnalysisDate(ts.toLocalDateTime());

        analysis.setFatContent(rs.getBigDecimal("fat_content"));
        analysis.setProteinContent(rs.getBigDecimal("protein_content"));
        analysis.setAcidity(rs.getBigDecimal("acidity"));
        analysis.setDensity(rs.getBigDecimal("density"));
        analysis.setAntibiotics(rs.getBoolean("antibiotics"));
        analysis.setPh(rs.getBigDecimal("ph"));
        analysis.setIsCompliant(rs.getBoolean("is_compliant"));
        analysis.setRejectionReason(rs.getString("rejection_reason"));
        analysis.setAnalyzedBy(rs.getInt("analyzed_by"));
        analysis.setAnalyzedByName(rs.getString("analyzed_by_name"));
        analysis.setValidatedBy(rs.getObject("validated_by") != null ? rs.getInt("validated_by") : null);

        ts = rs.getTimestamp("validated_at");
        if (ts != null) analysis.setValidatedAt(ts.toLocalDateTime());

        analysis.setNotes(rs.getString("notes"));

        ts = rs.getTimestamp("created_at");
        if (ts != null) analysis.setCreatedAt(ts.toLocalDateTime());

        // Joined fields
        try {
            analysis.setReceptionNumber(rs.getString("reception_number"));
            analysis.setSupplierName(rs.getString("supplier_name"));
            analysis.setMeasuredVolume(rs.getBigDecimal("measured_volume"));
        } catch (SQLException e) {
            // Ignore if columns not present
        }

        return analysis;
    }
    /**
     * Met à jour la validation d'une analyse
     */
    public boolean updateValidation(MilkAnalysis analysis) {
        String sql = "UPDATE milk_analysis SET validated_by = ?, validated_at = ?, " +
                "is_compliant = ?, rejection_reason = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, analysis.getValidatedBy());
            stmt.setTimestamp(2, Timestamp.valueOf(analysis.getValidatedAt()));
            stmt.setBoolean(3, analysis.getIsCompliant());
            stmt.setString(4, analysis.getRejectionReason());
            stmt.setLong(5, analysis.getId());

            int affectedRows = stmt.executeUpdate();
            logger.info("✅ Analyse {} validée", analysis.getId());
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.error("❌ Erreur validation analyse", e);
            return false;
        }
    }

    public Optional<MilkAnalysis> findById(Long id) {
        String sql = "SELECT ma.*, mr.reception_number, mr.measured_volume, s.name as supplier_name, " +
                "u.full_name as analyzed_by_name " +
                "FROM milk_analysis ma " +
                "JOIN milk_reception mr ON ma.reception_id = mr.id " +
                "LEFT JOIN supplier s ON mr.supplier_id = s.id " +
                "LEFT JOIN utilisateur u ON ma.analyzed_by = u.id " +
                "WHERE ma.id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("❌ Erreur récupération analyse par ID", e);
        }
        return Optional.empty();
    }

}