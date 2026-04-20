package com.giplait.inventory.application.service.supplychain.smp;

import com.giplait.inventory.application.dto.RawMaterialDTO;
import com.giplait.inventory.domain.model.RawMaterial;
import com.giplait.inventory.domain.valueobject.Money;
import com.giplait.inventory.domain.valueobject.Quantity;
import com.giplait.inventory.domain.valueobject.SKU;
import com.giplait.inventory.infrastructure.persistence.dao.RawMaterialDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class RawMaterialService {

    private static final Logger logger = LoggerFactory.getLogger(RawMaterialService.class);
    private final RawMaterialDAO rawMaterialDAO = new RawMaterialDAO();

    public RawMaterialDTO createMaterial(RawMaterialDTO dto) {
        logger.info("Création matière première: {}", dto.getSku());

        if (rawMaterialDAO.existsBySku(new SKU(dto.getSku()))) {
            throw new IllegalArgumentException("Le SKU " + dto.getSku() + " existe déjà");
        }

        RawMaterial material = dto.toRawMaterial();
        RawMaterial saved = rawMaterialDAO.save(material);

        return saved != null ? new RawMaterialDTO(saved) : null;
    }

    public RawMaterialDTO updateMaterial(RawMaterialDTO dto) {
        logger.info("Mise à jour matière première: {}", dto.getSku());

        RawMaterial existing = rawMaterialDAO.findById(dto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Matière première non trouvée"));

        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setCategory(RawMaterial.RawMaterialCategory.valueOf(dto.getCategory()));
        existing.setMinStock(new Quantity(dto.getMinStock(), existing.getCurrentStock().getUnit()));
        existing.setMaxStock(new Quantity(dto.getMaxStock(), existing.getCurrentStock().getUnit()));
        if (dto.getUnitPurchasePrice() != null) {
            existing.setUnitPurchasePrice(Money.DZD(dto.getUnitPurchasePrice()));
        }
        existing.setDefaultSupplierId(dto.getDefaultSupplierId());
        existing.setLeadTimeDays(dto.getLeadTimeDays());
        existing.setStorageLocation(dto.getStorageLocation());
        existing.setStorageConditions(dto.getStorageConditions());
        existing.setRequiresLabAnalysis(dto.isRequiresLabAnalysis());
        existing.setPerishable(dto.isPerishable());
        existing.setCurrentBatchExpiry(dto.getCurrentBatchExpiry());
        existing.setActive(dto.isActive());

        RawMaterial updated = rawMaterialDAO.save(existing);
        return updated != null ? new RawMaterialDTO(updated) : null;
    }

    public List<RawMaterialDTO> getAllMaterials() {
        return rawMaterialDAO.findAllActive().stream()
                .map(RawMaterialDTO::new)
                .collect(Collectors.toList());
    }

    public List<RawMaterialDTO> getMaterialsByCategory(String category) {
        RawMaterial.RawMaterialCategory cat = RawMaterial.RawMaterialCategory.valueOf(category);
        return rawMaterialDAO.findByCategory(cat).stream()
                .map(RawMaterialDTO::new)
                .collect(Collectors.toList());
    }

    public List<RawMaterialDTO> getLowStockMaterials() {
        return rawMaterialDAO.findLowStock().stream()
                .map(RawMaterialDTO::new)
                .collect(Collectors.toList());
    }

    public Optional<RawMaterialDTO> getMaterialById(Long id) {
        return rawMaterialDAO.findById(id).map(RawMaterialDTO::new);
    }

    public Optional<RawMaterialDTO> getMaterialBySku(String sku) {
        return rawMaterialDAO.findBySku(new SKU(sku)).map(RawMaterialDTO::new);
    }

    public void receiveStock(Long materialId, BigDecimal quantity, String batchNumber, LocalDate expiryDate) {
        RawMaterial material = rawMaterialDAO.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException("Matière première non trouvée"));

        Quantity qty = new Quantity(quantity, material.getCurrentStock().getUnit());
        material.receiveStock(qty);
        material.setCurrentBatchNumber(batchNumber);
        material.setCurrentBatchExpiry(expiryDate);
        rawMaterialDAO.save(material);

        logger.info("📦 Stock MP reçu: {} +{} {} (Lot: {})",
                material.getSku(), quantity, material.getCurrentStock().getUnit().getCode(), batchNumber);
    }

    public void consumeStock(Long materialId, BigDecimal quantity) {
        RawMaterial material = rawMaterialDAO.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException("Matière première non trouvée"));

        Quantity qty = new Quantity(quantity, material.getCurrentStock().getUnit());
        material.issueStock(qty);
        rawMaterialDAO.save(material);

        logger.info("📦 Stock MP consommé: {} -{} {}",
                material.getSku(), quantity, material.getCurrentStock().getUnit().getCode());
    }

    public BigDecimal getTotalStockValue() {
        return rawMaterialDAO.findAllActive().stream()
                .filter(m -> m.getUnitPurchasePrice() != null)
                .map(m -> m.getCurrentStock().getValue().multiply(m.getUnitPurchasePrice().getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getLowStockCount() {
        return rawMaterialDAO.findLowStock().size();
    }
}