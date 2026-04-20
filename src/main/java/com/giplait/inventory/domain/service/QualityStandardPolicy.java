package com.giplait.inventory.domain.service;

import com.giplait.inventory.domain.model.MilkAnalysis;
import java.math.BigDecimal;

/**
 * Politique de qualité pour le lait cru.
 * Centralise les règles métier de conformité.
 * Ces valeurs pourraient être chargées depuis une table de configuration.
 */
public class QualityStandardPolicy {

    // Seuils de conformité (pourraient être chargés depuis la base de données)
    public static final BigDecimal MIN_FAT = new BigDecimal("3.5");        // Matière grasse minimum (%)
    public static final BigDecimal MIN_PROTEIN = new BigDecimal("3.0");    // Protéines minimum (%)
    public static final BigDecimal MAX_ACIDITY = new BigDecimal("18.0");   // Acidité maximum (°D)
    public static final BigDecimal MIN_PH = new BigDecimal("6.6");         // pH minimum
    public static final BigDecimal MAX_PH = new BigDecimal("6.8");         // pH maximum
    public static final BigDecimal MIN_DENSITY = new BigDecimal("1.028");  // Densité minimum
    public static final BigDecimal MAX_DENSITY = new BigDecimal("1.034");  // Densité maximum

    /**
     * Vérifie la conformité complète d'un échantillon de lait cru
     * @param analysis L'analyse à vérifier
     * @return true si tous les critères sont respectés
     */
    public static boolean checkRawMilkCompliance(MilkAnalysis analysis) {
        // Critère éliminatoire : présence d'antibiotiques
        if (analysis.getAntibiotics() != null && analysis.getAntibiotics()) {
            return false;
        }

        // Matière grasse
        if (analysis.getFatContent() != null &&
                analysis.getFatContent().compareTo(MIN_FAT) < 0) {
            return false;
        }

        // Protéines
        if (analysis.getProteinContent() != null &&
                analysis.getProteinContent().compareTo(MIN_PROTEIN) < 0) {
            return false;
        }

        // Acidité
        if (analysis.getAcidity() != null &&
                analysis.getAcidity().compareTo(MAX_ACIDITY) > 0) {
            return false;
        }

        // pH
        if (analysis.getPh() != null) {
            if (analysis.getPh().compareTo(MIN_PH) < 0 ||
                    analysis.getPh().compareTo(MAX_PH) > 0) {
                return false;
            }
        }

        // Densité (optionnel)
        if (analysis.getDensity() != null) {
            if (analysis.getDensity().compareTo(MIN_DENSITY) < 0 ||
                    analysis.getDensity().compareTo(MAX_DENSITY) > 0) {
                return false;
            }
        }

        return true;
    }

    /**
     * Retourne un message détaillé expliquant pourquoi le lait n'est pas conforme
     * @param analysis L'analyse non conforme
     * @return Message explicatif
     */
    public static String getNonComplianceReason(MilkAnalysis analysis) {
        StringBuilder reason = new StringBuilder();

        if (analysis.getAntibiotics() != null && analysis.getAntibiotics()) {
            reason.append("• Présence d'antibiotiques détectée\n");
        }
        if (analysis.getFatContent() != null && analysis.getFatContent().compareTo(MIN_FAT) < 0) {
            reason.append("• Matière grasse insuffisante: ").append(analysis.getFatContent())
                    .append("% (minimum: ").append(MIN_FAT).append("%)\n");
        }
        if (analysis.getProteinContent() != null && analysis.getProteinContent().compareTo(MIN_PROTEIN) < 0) {
            reason.append("• Protéines insuffisantes: ").append(analysis.getProteinContent())
                    .append("% (minimum: ").append(MIN_PROTEIN).append("%)\n");
        }
        if (analysis.getAcidity() != null && analysis.getAcidity().compareTo(MAX_ACIDITY) > 0) {
            reason.append("• Acidité trop élevée: ").append(analysis.getAcidity())
                    .append("°D (maximum: ").append(MAX_ACIDITY).append("°D)\n");
        }
        if (analysis.getPh() != null) {
            if (analysis.getPh().compareTo(MIN_PH) < 0) {
                reason.append("• pH trop bas: ").append(analysis.getPh())
                        .append(" (minimum: ").append(MIN_PH).append(")\n");
            } else if (analysis.getPh().compareTo(MAX_PH) > 0) {
                reason.append("• pH trop élevé: ").append(analysis.getPh())
                        .append(" (maximum: ").append(MAX_PH).append(")\n");
            }
        }

        return reason.toString();
    }
}