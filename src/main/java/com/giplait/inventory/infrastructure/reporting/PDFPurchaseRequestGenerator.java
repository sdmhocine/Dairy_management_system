package com.giplait.inventory.infrastructure.reporting;

import com.giplait.inventory.application.dto.PurchaseRequestVoucherDTO;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;

public class PDFPurchaseRequestGenerator {

    public static void generateRequest(PurchaseRequestVoucherDTO request, String filePath) throws Exception {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        // Polices
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL);
        Font boldFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);

        // En-tête
        Paragraph title = new Paragraph("GIPLAIT SAÏDA", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph subtitle = new Paragraph("DEMANDE D'ACHAT", headerFont);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        document.add(subtitle);

        document.add(Chunk.NEWLINE);

        // Ligne de séparation
        PdfPTable separator = new PdfPTable(1);
        separator.setWidthPercentage(100);
        PdfPCell cell = new PdfPCell(new Phrase(""));
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderWidth(1);
        separator.addCell(cell);
        document.add(separator);

        document.add(Chunk.NEWLINE);

        // Informations générales
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setWidths(new float[]{30, 70});

        addRow(infoTable, "N° Demande:", request.getRequestNumber(), boldFont, normalFont);
        addRow(infoTable, "Date:", request.getFormattedDate(), boldFont, normalFont);
        addRow(infoTable, "Urgence:", request.getUrgencyLabel(), boldFont, normalFont);
        addRow(infoTable, "Statut:", request.getStatusLabel(), boldFont, normalFont);

        document.add(infoTable);
        document.add(Chunk.NEWLINE);

        // Fournisseur
        PdfPTable supplierTable = new PdfPTable(1);
        supplierTable.setWidthPercentage(100);
        PdfPCell supplierTitle = new PdfPCell(new Phrase("FOURNISSEUR", headerFont));
        supplierTitle.setBackgroundColor(BaseColor.LIGHT_GRAY);
        supplierTitle.setPadding(5);
        supplierTable.addCell(supplierTitle);
        document.add(supplierTable);

        PdfPTable supplierInfo = new PdfPTable(1);
        supplierInfo.setWidthPercentage(100);
        addRow(supplierInfo, request.getSupplierName() != null ? request.getSupplierName() : "Non spécifié", normalFont);
        document.add(supplierInfo);

        document.add(Chunk.NEWLINE);

        // Détails du produit
        PdfPTable productTable = new PdfPTable(1);
        productTable.setWidthPercentage(100);
        PdfPCell productTitle = new PdfPCell(new Phrase("PRODUIT DEMANDÉ", headerFont));
        productTitle.setBackgroundColor(BaseColor.LIGHT_GRAY);
        productTitle.setPadding(5);
        productTable.addCell(productTitle);
        document.add(productTable);

        PdfPTable productDetails = new PdfPTable(4);
        productDetails.setWidthPercentage(100);
        productDetails.setWidths(new float[]{25, 35, 20, 20});

        // En-tête
        addHeader(productDetails, "Produit", "SKU", "Quantité", "Prix unitaire");

        // Données
        productDetails.addCell(new Phrase(request.getProductName(), normalFont));
        productDetails.addCell(new Phrase(request.getProductSku() != null ? request.getProductSku() : "Nouveau produit", normalFont));
        productDetails.addCell(new Phrase(request.getQuantity() + " " + request.getUnit(), normalFont));
        productDetails.addCell(new Phrase(request.getEstimatedPrice() != null ? request.getEstimatedPrice() + " DA" : "À définir", normalFont));

        document.add(productDetails);

        document.add(Chunk.NEWLINE);

        // Total estimé
        if (request.getEstimatedPrice() != null) {
            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(50);
            totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.setWidths(new float[]{50, 50});

            addRow(totalTable, "Total estimé:", request.getTotalPrice() + " DA", boldFont, boldFont);
            document.add(totalTable);
            document.add(Chunk.NEWLINE);
        }

        // Motif
        PdfPTable reasonTable = new PdfPTable(1);
        reasonTable.setWidthPercentage(100);
        PdfPCell reasonTitle = new PdfPCell(new Phrase("MOTIF DE LA DEMANDE", headerFont));
        reasonTitle.setBackgroundColor(BaseColor.LIGHT_GRAY);
        reasonTitle.setPadding(5);
        reasonTable.addCell(reasonTitle);
        document.add(reasonTable);

        PdfPTable reasonText = new PdfPTable(1);
        reasonText.setWidthPercentage(100);
        addRow(reasonText, request.getReason() != null ? request.getReason() : "Non spécifié", normalFont);
        document.add(reasonText);

        document.add(Chunk.NEWLINE);

        // Notes
        if (request.getNotes() != null && !request.getNotes().isEmpty()) {
            PdfPTable notesTable = new PdfPTable(1);
            notesTable.setWidthPercentage(100);
            PdfPCell notesTitle = new PdfPCell(new Phrase("NOTES", headerFont));
            notesTitle.setBackgroundColor(BaseColor.LIGHT_GRAY);
            notesTitle.setPadding(5);
            notesTable.addCell(notesTitle);
            document.add(notesTable);

            PdfPTable notesText = new PdfPTable(1);
            notesText.setWidthPercentage(100);
            addRow(notesText, request.getNotes(), normalFont);
            document.add(notesText);

            document.add(Chunk.NEWLINE);
        }

        // Signatures
        PdfPTable signatureTable = new PdfPTable(3);
        signatureTable.setWidthPercentage(90);
        signatureTable.setWidths(new float[]{33, 33, 34});
        signatureTable.setHorizontalAlignment(Element.ALIGN_CENTER);

        addSignatureCell(signatureTable, "Demandeur\n" + request.getRequesterName());
        addSignatureCell(signatureTable, "Responsable Achats");
        addSignatureCell(signatureTable, "Direction");

        document.add(signatureTable);

        document.add(Chunk.NEWLINE);

        // Pied de page
        Paragraph footer = new Paragraph("Ce document est une demande d'achat. À traiter par le service achats.",
                new Font(Font.FontFamily.HELVETICA, 8, Font.ITALIC));
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        document.close();
    }

    private static void addRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(5);
        table.addCell(valueCell);
    }

    private static void addRow(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(5);
        table.addCell(cell);
    }

    private static void addHeader(PdfPTable table, String col1, String col2, String col3, String col4) {
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);

        PdfPCell cell1 = new PdfPCell(new Phrase(col1, headerFont));
        cell1.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell1.setPadding(8);
        table.addCell(cell1);

        PdfPCell cell2 = new PdfPCell(new Phrase(col2, headerFont));
        cell2.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell2.setPadding(8);
        table.addCell(cell2);

        PdfPCell cell3 = new PdfPCell(new Phrase(col3, headerFont));
        cell3.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell3.setPadding(8);
        table.addCell(cell3);

        PdfPCell cell4 = new PdfPCell(new Phrase(col4, headerFont));
        cell4.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell4.setPadding(8);
        table.addCell(cell4);
    }

    private static void addSignatureCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL)));
        cell.setBorder(Rectangle.BOX);
        cell.setPadding(20);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }
}