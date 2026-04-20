package com.giplait.inventory.application.service.supplychain.reception;

import com.giplait.inventory.application.dto.ProductDTO;
import com.giplait.inventory.application.service.ProductService;
import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.domain.model.GoodsReception;
import com.giplait.inventory.domain.model.GoodsReceptionLine;
import com.giplait.inventory.infrastructure.persistence.dao.GoodsReceptionDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

public class GoodsReceptionService {

    private static final Logger logger = LoggerFactory.getLogger(GoodsReceptionService.class);

    private final GoodsReceptionDAO receptionDAO = new GoodsReceptionDAO();
    private final ProductService productService = new ProductService();

    /**
     * Crée une nouvelle réception de marchandises (Statut: EN_ATTENTE)
     */
    public GoodsReception createReception(GoodsReception reception) {
        logger.info("📦 Création réception marchandises: Type={}, Supplier={}",
                reception.getReceptionType(), reception.getSupplierId());

        reception.setStatus(GoodsReception.Status.EN_ATTENTE);
        reception.setReceivedBy(SessionManager.getCurrentUser().getId());

        GoodsReception saved = receptionDAO.save(reception);

        if (saved != null) {
            logger.info("✅ Réception créée: {}", saved.getReceptionNumber());
        }

        return saved;
    }
    public GoodsReception getReceptionById(Long id) {
        return receptionDAO.findById(id).orElse(null);
    }

    /**
     * Récupère les réceptions en attente de validation SMP
     */
    public List<GoodsReception> getPendingValidations() {
        return receptionDAO.findByStatus(GoodsReception.Status.EN_ATTENTE);
    }

    /**
     * Récupère toutes les réceptions
     */
    public List<GoodsReception> getAllReceptions() {
        return receptionDAO.findAll();
    }

    /**
     * Valide une réception (action SMP)
     */
    public void validateReception(Long receptionId, GoodsReception.Status decision,
                                  String comments, List<GoodsReceptionLine> validatedLines) {
        logger.info("🔍 Validation SMP - Réception: {}, Décision: {}", receptionId, decision);

        GoodsReception reception = receptionDAO.findById(receptionId)
                .orElseThrow(() -> new IllegalArgumentException("Réception non trouvée: " + receptionId));

        // Mise à jour des lignes avec les quantités acceptées/refusées
        for (GoodsReceptionLine line : validatedLines) {
            receptionDAO.updateLineValidation(line);

            // Si accepté, ajouter au stock
            if (line.getStatus() == GoodsReceptionLine.LineStatus.ACCEPTE &&
                    line.getQuantityAccepted().compareTo(BigDecimal.ZERO) > 0) {
                addToStock(line);
            }
        }

        // Mise à jour du statut de la réception
        reception.setStatus(decision);
        reception.setValidatedBy(SessionManager.getCurrentUser().getId());
        reception.setValidatedAt(java.time.LocalDateTime.now());
        reception.setNotes(reception.getNotes() + "\n[SMP] " + comments);

        receptionDAO.updateStatus(reception);

        logger.info("✅ Validation terminée - Réception: {}", receptionId);
    }

    /**
     * Ajoute les articles acceptés au stock
     */
    private void addToStock(GoodsReceptionLine line) {
        try {
            ProductDTO product = productService.getProductBySku(line.getProductSku()).orElse(null);

            if (product == null) {
                // Créer le produit s'il n'existe pas
                product = new ProductDTO();
                product.setSku(line.getProductSku());
                product.setName(line.getProductName());
                product.setCategory(line.getProductCategory().name());
                product.setUnit(line.getUnit());
                product.setCurrentStock(BigDecimal.ZERO);
                product.setUnitPrice(line.getUnitPrice());
                product.setActive(true);

                product = productService.createProduct(product);
                logger.info("📦 Nouveau produit créé: {}", line.getProductSku());
            }

            if (product != null) {
                productService.receiveStock(product.getId(), line.getQuantityAccepted());
                logger.info("📈 Stock mis à jour: +{} {} de {}",
                        line.getQuantityAccepted(), line.getUnit(), line.getProductName());
            }

        } catch (Exception e) {
            logger.error("❌ Erreur lors de l'ajout au stock: {}", e.getMessage());
        }
    }
}