package com.giplait.inventory.application.service;

import com.giplait.inventory.domain.model.Voucher;
import com.giplait.inventory.infrastructure.persistence.dao.VoucherDAO;
import com.giplait.inventory.infrastructure.reporting.PDFVoucherGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class VoucherService {

    private static final Logger logger = LoggerFactory.getLogger(VoucherService.class);
    private final VoucherDAO voucherDAO = new VoucherDAO();

    /** 
     * Generate a reception voucher for milk reception
     */
    public Voucher generateMilkReceptionVoucher(Long receptionId, String receptionNumber,
                                                Map<String, Object> data) {
        String voucherNumber = generateVoucherNumber("REC-LAIT");

        Voucher voucher = new Voucher();
        voucher.setVoucherNumber(voucherNumber);
        voucher.setVoucherType(Voucher.VoucherType.RECEPTION_LAIT);
        voucher.setReferenceId(receptionId);
        voucher.setReferenceNumber(receptionNumber);
        voucher.setGeneratedBy(SessionManager.getCurrentUserId());

        // Add data for PDF
        data.put("voucherNumber", voucherNumber);
        data.put("generatedDate", LocalDateTime.now());
        data.put("generatedBy", SessionManager.getCurrentUserFullName());

        try {
            String filePath = PDFVoucherGenerator.generateMilkReceptionVoucher(data);
            voucher.setFilePath(filePath);
            voucher.setStatus(Voucher.VoucherStatus.GENERATED);

            Voucher saved = voucherDAO.save(voucher);
            logger.info("✅ Voucher generated: {}", voucherNumber);
            return saved;

        } catch (Exception e) {
            logger.error("❌ Failed to generate voucher: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Generate a goods reception voucher
     */
    public Voucher generateGoodsReceptionVoucher(Long receptionId, String receptionNumber,
                                                 Map<String, Object> data) {
        String voucherNumber = generateVoucherNumber("REC-MARCH");

        Voucher voucher = new Voucher();
        voucher.setVoucherNumber(voucherNumber);
        voucher.setVoucherType(Voucher.VoucherType.RECEPTION_MARCHANDISE);
        voucher.setReferenceId(receptionId);
        voucher.setReferenceNumber(receptionNumber);
        voucher.setGeneratedBy(SessionManager.getCurrentUserId());

        data.put("voucherNumber", voucherNumber);
        data.put("generatedDate", LocalDateTime.now());
        data.put("generatedBy", SessionManager.getCurrentUserFullName());

        try {
            String filePath = PDFVoucherGenerator.generateGoodsReceptionVoucher(data);
            voucher.setFilePath(filePath);
            voucher.setStatus(Voucher.VoucherStatus.GENERATED);

            Voucher saved = voucherDAO.save(voucher);
            logger.info("✅ Voucher generated: {}", voucherNumber);
            return saved;

        } catch (Exception e) {
            logger.error("❌ Failed to generate voucher: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Generate SMP validation voucher
     */
    public Voucher generateSmpValidationVoucher(Long receptionId, String receptionNumber,
                                                Map<String, Object> data) {
        String voucherNumber = generateVoucherNumber("SMP-VAL");

        Voucher voucher = new Voucher();
        voucher.setVoucherNumber(voucherNumber);
        voucher.setVoucherType(Voucher.VoucherType.VALIDATION_SMP);
        voucher.setReferenceId(receptionId);
        voucher.setReferenceNumber(receptionNumber);
        voucher.setGeneratedBy(SessionManager.getCurrentUserId());

        data.put("voucherNumber", voucherNumber);
        data.put("generatedDate", LocalDateTime.now());
        data.put("validatedBy", SessionManager.getCurrentUserFullName());

        try {
            String filePath = PDFVoucherGenerator.generateSmpValidationVoucher(data);
            voucher.setFilePath(filePath);
            voucher.setStatus(Voucher.VoucherStatus.GENERATED);

            Voucher saved = voucherDAO.save(voucher);
            logger.info("✅ Voucher generated: {}", voucherNumber);
            return saved;

        } catch (Exception e) {
            logger.error("❌ Failed to generate voucher: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Generate supply request voucher (Bon de sortie MP)
     */
    public Voucher generateSupplyRequestVoucher(Long requestId, String requestNumber,
                                                Map<String, Object> data) {
        String voucherNumber = generateVoucherNumber("SORTIE-MP");

        Voucher voucher = new Voucher();
        voucher.setVoucherNumber(voucherNumber);
        voucher.setVoucherType(Voucher.VoucherType.SUPPLY_REQUEST);
        voucher.setReferenceId(requestId);
        voucher.setReferenceNumber(requestNumber);
        voucher.setGeneratedBy(SessionManager.getCurrentUserId());

        data.put("voucherNumber", voucherNumber);
        data.put("generatedDate", LocalDateTime.now());
        data.put("deliveredBy", SessionManager.getCurrentUserFullName());

        try {
            String filePath = PDFVoucherGenerator.generateSupplyDeliveryVoucher(data);
            voucher.setFilePath(filePath);
            voucher.setStatus(Voucher.VoucherStatus.GENERATED);

            Voucher saved = voucherDAO.save(voucher);
            logger.info("✅ Voucher generated: {}", voucherNumber);
            return saved;

        } catch (Exception e) {
            logger.error("❌ Failed to generate voucher: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Generate purchase request voucher
     */
    public Voucher generatePurchaseRequestVoucher(Long requestId, String requestNumber,
                                                  Map<String, Object> data) {
        String voucherNumber = generateVoucherNumber("DA");

        Voucher voucher = new Voucher();
        voucher.setVoucherNumber(voucherNumber);
        voucher.setVoucherType(Voucher.VoucherType.PURCHASE_REQUEST);
        voucher.setReferenceId(requestId);
        voucher.setReferenceNumber(requestNumber);
        voucher.setGeneratedBy(SessionManager.getCurrentUserId());

        data.put("voucherNumber", voucherNumber);
        data.put("generatedDate", LocalDateTime.now());
        data.put("requestedBy", SessionManager.getCurrentUserFullName());

        try {
            String filePath = PDFVoucherGenerator.generatePurchaseRequestVoucher(data);
            voucher.setFilePath(filePath);
            voucher.setStatus(Voucher.VoucherStatus.GENERATED);

            Voucher saved = voucherDAO.save(voucher);
            logger.info("✅ Voucher generated: {}", voucherNumber);
            return saved;

        } catch (Exception e) {
            logger.error("❌ Failed to generate voucher: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Generate production declaration voucher
     */
    public Voucher generateProductionVoucher(Long declarationId, String declarationNumber,
                                             Map<String, Object> data) {
        String voucherNumber = generateVoucherNumber("PROD");

        Voucher voucher = new Voucher();
        voucher.setVoucherNumber(voucherNumber);
        voucher.setVoucherType(Voucher.VoucherType.PRODUCTION_DECLARATION);
        voucher.setReferenceId(declarationId);
        voucher.setReferenceNumber(declarationNumber);
        voucher.setGeneratedBy(SessionManager.getCurrentUserId());

        data.put("voucherNumber", voucherNumber);
        data.put("generatedDate", LocalDateTime.now());
        data.put("declaredBy", SessionManager.getCurrentUserFullName());

        try {
            String filePath = PDFVoucherGenerator.generateProductionVoucher(data);
            voucher.setFilePath(filePath);
            voucher.setStatus(Voucher.VoucherStatus.GENERATED);

            Voucher saved = voucherDAO.save(voucher);
            logger.info("✅ Voucher generated: {}", voucherNumber);
            return saved;

        } catch (Exception e) {
            logger.error("❌ Failed to generate voucher: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Generate client order voucher (Bon de commande client)
     */
    public Voucher generateClientOrderVoucher(Long orderId, String orderNumber,
                                              Map<String, Object> data) {
        String voucherNumber = generateVoucherNumber("CMD");

        Voucher voucher = new Voucher();
        voucher.setVoucherNumber(voucherNumber);
        voucher.setVoucherType(Voucher.VoucherType.CLIENT_ORDER);
        voucher.setReferenceId(orderId);
        voucher.setReferenceNumber(orderNumber);
        voucher.setGeneratedBy(SessionManager.getCurrentUserId());

        data.put("voucherNumber", voucherNumber);
        data.put("generatedDate", LocalDateTime.now());
        data.put("commercial", SessionManager.getCurrentUserFullName());

        try {
            String filePath = PDFVoucherGenerator.generateClientOrderVoucher(data);
            voucher.setFilePath(filePath);
            voucher.setStatus(Voucher.VoucherStatus.GENERATED);

            Voucher saved = voucherDAO.save(voucher);
            logger.info("✅ Voucher generated: {}", voucherNumber);
            return saved;

        } catch (Exception e) {
            logger.error("❌ Failed to generate voucher: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Generate delivery note (Bon de livraison)
     */
    public Voucher generateDeliveryNote(Long deliveryId, String deliveryNumber,
                                        Map<String, Object> data) {
        String voucherNumber = generateVoucherNumber("BL");

        Voucher voucher = new Voucher();
        voucher.setVoucherNumber(voucherNumber);
        voucher.setVoucherType(Voucher.VoucherType.DELIVERY_NOTE);
        voucher.setReferenceId(deliveryId);
        voucher.setReferenceNumber(deliveryNumber);
        voucher.setGeneratedBy(SessionManager.getCurrentUserId());

        data.put("voucherNumber", voucherNumber);
        data.put("generatedDate", LocalDateTime.now());
        data.put("deliveredBy", SessionManager.getCurrentUserFullName());

        try {
            String filePath = PDFVoucherGenerator.generateDeliveryNote(data);
            voucher.setFilePath(filePath);
            voucher.setStatus(Voucher.VoucherStatus.GENERATED);

            Voucher saved = voucherDAO.save(voucher);
            logger.info("✅ Voucher generated: {}", voucherNumber);
            return saved;

        } catch (Exception e) {
            logger.error("❌ Failed to generate voucher: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Generate purchase order (Bon de commande fournisseur)
     */
    public Voucher generatePurchaseOrder(Long orderId, String orderNumber,
                                         Map<String, Object> data) {
        String voucherNumber = generateVoucherNumber("BC");

        Voucher voucher = new Voucher();
        voucher.setVoucherNumber(voucherNumber);
        voucher.setVoucherType(Voucher.VoucherType.PURCHASE_ORDER);
        voucher.setReferenceId(orderId);
        voucher.setReferenceNumber(orderNumber);
        voucher.setGeneratedBy(SessionManager.getCurrentUserId());

        data.put("voucherNumber", voucherNumber);
        data.put("generatedDate", LocalDateTime.now());
        data.put("issuedBy", SessionManager.getCurrentUserFullName());

        try {
            String filePath = PDFVoucherGenerator.generatePurchaseOrder(data);
            voucher.setFilePath(filePath);
            voucher.setStatus(Voucher.VoucherStatus.GENERATED);

            Voucher saved = voucherDAO.save(voucher);
            logger.info("✅ Voucher generated: {}", voucherNumber);
            return saved;

        } catch (Exception e) {
            logger.error("❌ Failed to generate voucher: {}", e.getMessage());
            return null;
        }
    }

    private String generateVoucherNumber(String prefix) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        String sequence = String.format("%04d", voucherDAO.getNextSequence(prefix, date));
        return prefix + "-" + date + "-" + sequence;
    }
}