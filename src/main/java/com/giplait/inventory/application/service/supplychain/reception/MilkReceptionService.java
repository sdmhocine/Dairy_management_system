package com.giplait.inventory.application.service.supplychain.reception;

import com.giplait.inventory.application.dto.ProductDTO;
import com.giplait.inventory.application.service.ProductService;
import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.domain.model.MilkAnalysis;
import com.giplait.inventory.domain.model.MilkReception;
import com.giplait.inventory.infrastructure.persistence.dao.MilkAnalysisDAO;
import com.giplait.inventory.infrastructure.persistence.dao.MilkReceptionDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

public class MilkReceptionService {

    private static final Logger logger = LoggerFactory.getLogger(MilkReceptionService.class);

    private final MilkReceptionDAO receptionDAO = new MilkReceptionDAO();
    private final MilkAnalysisDAO analysisDAO = new MilkAnalysisDAO();
    private final ProductService productService = new ProductService();

    private static final String RAW_MILK_SKU = "MP-LAIT-CRU";

    public MilkReception createReception(MilkReception reception) {
        logger.info("📥 Création réception lait: {}", reception.getSupplierId());

        reception.setStatus(MilkReception.Status.EN_ATTENTE);
        reception.setReceivedBy(SessionManager.getCurrentUser().getId());

        MilkReception saved = receptionDAO.save(reception);

        if (saved != null) {
            logger.info("✅ Réception créée: {} - Volume: {} L",
                    saved.getReceptionNumber(), saved.getMeasuredVolume());
        }

        return saved;
    }

    public MilkAnalysis submitAnalysis(MilkAnalysis analysis) {
        logger.info("🔬 Soumission analyse pour réception: {}", analysis.getReceptionId());

        analysis.setAnalyzedBy(SessionManager.getCurrentUser().getId());

        boolean isCompliant = evaluateCompliance(analysis);
        analysis.setIsCompliant(isCompliant);

        if (!isCompliant && analysis.getRejectionReason() == null) {
            analysis.setRejectionReason("Non-conformité aux normes qualité");
        }

        MilkAnalysis saved = analysisDAO.save(analysis);

        MilkReception reception = receptionDAO.findById(analysis.getReceptionId()).orElse(null);
        if (reception != null) {
            reception.setStatus(MilkReception.Status.ECHANTILLONNE);
            receptionDAO.updateStatus(reception.getId(), MilkReception.Status.ECHANTILLONNE,
                    "Analyse N°" + saved.getAnalysisNumber() + " enregistrée");
        }

        return saved;
    }

    public void validateAnalysis(Long analysisId, boolean approved, String comments) {
        logger.info("✅ Validation analyse: {} - Décision: {}", analysisId, approved ? "ACCEPTÉ" : "REFUSÉ");

        MilkAnalysis analysis = analysisDAO.findById(analysisId).orElse(null);
        if (analysis == null) {
            throw new IllegalArgumentException("Analyse non trouvée: " + analysisId);
        }

        analysis.setValidatedBy(SessionManager.getCurrentUser().getId());
        analysis.setValidatedAt(java.time.LocalDateTime.now());

        if (!approved) {
            analysis.setIsCompliant(false);
            analysis.setRejectionReason(comments != null ? comments : "Refusé par le laboratoire");
        }

        analysisDAO.updateValidation(analysis);

        MilkReception reception = receptionDAO.findById(analysis.getReceptionId()).orElse(null);
        if (reception != null) {
            if (approved && analysis.getIsCompliant()) {
                reception.setStatus(MilkReception.Status.ACCEPTE);
                receptionDAO.updateStatus(reception.getId(), MilkReception.Status.ACCEPTE,
                        "Validé par " + SessionManager.getCurrentUser().getFullName());

                addMilkToStock(reception);

            } else {
                reception.setStatus(MilkReception.Status.REFUSE);
                receptionDAO.updateStatus(reception.getId(), MilkReception.Status.REFUSE,
                        "REFUSÉ: " + analysis.getRejectionReason());
            }
        }

        logger.info("✅ Traitement terminé pour réception: {}", analysis.getReceptionId());
    }

    private void addMilkToStock(MilkReception reception) {
        try {
            ProductDTO milkProduct = productService.getProductBySku(RAW_MILK_SKU).orElse(null);

            if (milkProduct == null) {
                milkProduct = new ProductDTO();
                milkProduct.setSku(RAW_MILK_SKU);
                milkProduct.setName("Lait Cru de Collecte");
                milkProduct.setCategory("MP");
                milkProduct.setUnit("L");
                milkProduct.setCurrentStock(BigDecimal.ZERO);
                milkProduct.setReorderPoint(new BigDecimal("1000"));
                milkProduct.setMaxStock(new BigDecimal("50000"));
                milkProduct.setUnitPrice(new BigDecimal("50.00"));
                milkProduct.setActive(true);

                milkProduct = productService.createProduct(milkProduct);
                logger.info("📦 Produit 'Lait Cru' créé dans le stock");
            }

            if (milkProduct != null && reception.getMeasuredVolume() != null) {
                productService.receiveStock(milkProduct.getId(), reception.getMeasuredVolume());
                logger.info("📈 Stock mis à jour: +{} L de lait cru", reception.getMeasuredVolume());
            }

        } catch (Exception e) {
            logger.error("❌ Erreur lors de l'ajout au stock", e);
            throw new RuntimeException("Erreur stock: " + e.getMessage());
        }
    }

    private boolean evaluateCompliance(MilkAnalysis analysis) {
        boolean compliant = true;

        if (analysis.getFatContent() != null && analysis.getFatContent().compareTo(new BigDecimal("3.5")) < 0) {
            compliant = false;
        }
        if (analysis.getProteinContent() != null && analysis.getProteinContent().compareTo(new BigDecimal("3.0")) < 0) {
            compliant = false;
        }
        if (analysis.getAcidity() != null && analysis.getAcidity().compareTo(new BigDecimal("18")) > 0) {
            compliant = false;
        }
        if (analysis.getAntibiotics() != null && analysis.getAntibiotics()) {
            compliant = false;
        }
        if (analysis.getPh() != null) {
            if (analysis.getPh().compareTo(new BigDecimal("6.6")) < 0 ||
                    analysis.getPh().compareTo(new BigDecimal("6.8")) > 0) {
                compliant = false;
            }
        }

        return compliant;
    }

    public List<MilkReception> getPendingReceptions() {
        return receptionDAO.findPendingAnalysis();
    }

    public List<MilkReception> getAllReceptions() {
        return receptionDAO.findAll();
    }
}