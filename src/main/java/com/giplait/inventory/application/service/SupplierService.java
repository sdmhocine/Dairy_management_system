package com.giplait.inventory.application.service;

import com.giplait.inventory.application.dto.SupplierDTO;
import com.giplait.inventory.domain.model.Supplier;
import com.giplait.inventory.domain.repository.SupplierRepository;
import com.giplait.inventory.infrastructure.persistence.dao.SupplierDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SupplierService {

    private static final Logger logger = LoggerFactory.getLogger(SupplierService.class);
    private final SupplierRepository supplierRepository;

    public SupplierService() {
        this.supplierRepository = new SupplierDAO();
    }

    public SupplierDTO createSupplier(SupplierDTO dto) {
        logger.info("Création du fournisseur: {}", dto.getCode());

        if (supplierRepository.existsByCode(dto.getCode())) {
            throw new IllegalArgumentException("Le code fournisseur " + dto.getCode() + " existe déjà");
        }

        Supplier supplier = dto.toSupplier();
        Supplier saved = supplierRepository.save(supplier);

        if (saved == null) return null;
        return new SupplierDTO(saved);
    }

    public SupplierDTO updateSupplier(SupplierDTO dto) {
        logger.info("Mise à jour du fournisseur: {}", dto.getCode());

        Optional<Supplier> existing = supplierRepository.findById(dto.getId());
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Fournisseur non trouvé");
        }

        Supplier supplier = dto.toSupplier();
        Supplier updated = supplierRepository.save(supplier);

        return updated != null ? new SupplierDTO(updated) : null;
    }

    public Optional<SupplierDTO> getSupplierById(Long id) {
        return supplierRepository.findById(id).map(SupplierDTO::new);
    }

    public List<SupplierDTO> getAllActiveSuppliers() {
        return supplierRepository.findAllActive().stream()
                .map(SupplierDTO::new)
                .collect(Collectors.toList());
    }

    public List<SupplierDTO> getAllSuppliers() {
        return supplierRepository.findAll().stream()
                .map(SupplierDTO::new)
                .collect(Collectors.toList());
    }

    public List<SupplierDTO> searchSuppliers(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllActiveSuppliers();
        }
        return supplierRepository.findByName(searchTerm.trim()).stream()
                .map(SupplierDTO::new)
                .collect(Collectors.toList());
    }

    public boolean deleteSupplier(Long id) {
        try {
            supplierRepository.delete(id);
            return true;
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression", e);
            return false;
        }
    }

    public long count() {
        return supplierRepository.count();
    }

    public List<String> getAllSupplierNames() {
        return ((SupplierDAO) supplierRepository).findAllNames();
    }
}