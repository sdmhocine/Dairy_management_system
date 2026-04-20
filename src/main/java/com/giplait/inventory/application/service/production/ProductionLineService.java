package com.giplait.inventory.application.service.production;

import com.giplait.inventory.domain.model.ProductionLine;
import com.giplait.inventory.infrastructure.persistence.dao.ProductionLineDAO;
import java.util.List;

public class ProductionLineService {

    private final ProductionLineDAO lineDAO = new ProductionLineDAO();

    public List<ProductionLine> getAllActiveLines() {
        return lineDAO.findAllActive();
    }

    public ProductionLine getLineById(Long id) {
        return lineDAO.findById(id).orElse(null);
    }

    public List<ProductionLine> getLinesByType(String type) {
        return lineDAO.findByType(type);
    }
}