package com.giplait.inventory.presentation.builder;

import com.giplait.inventory.application.service.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.*;
import java.util.function.Consumer;

public class DashboardBuilder {

    private final Consumer<String> navigationHandler;
    private final String userRole;

    public DashboardBuilder(Consumer<String> navigationHandler) {
        this.navigationHandler = navigationHandler;
        this.userRole = SessionManager.getCurrentUserRole();
    }

    public List<Node> buildDashboard() {
        List<Node> sections = new ArrayList<>();

        switch (userRole) {
            case "ADMIN":
                sections.add(createAdminSection());
                sections.add(createSectionHeader("🚚 SUPPLY CHAIN"));
                sections.add(createCardRow(getReceptionCards()));
                sections.add(createCardRow(getSmpCards()));
                sections.add(createSectionHeader("🔬 QUALITÉ & LABORATOIRE"));
                sections.add(createCardRow(getLabCards()));
                sections.add(createSectionHeader("🏭 PRODUCTION"));
                sections.add(createCardRow(getProductionCards()));
                sections.add(createSectionHeader("👥 COMMERCIAL"));
                sections.add(createCardRow(getCommercialCards()));
                sections.add(createSectionHeader("🛒 ACHATS"));
                sections.add(createCardRow(getAchatCards()));
                sections.add(createSectionHeader("💰 COMPTABILITÉ"));
                sections.add(createCardRow(getComptabiliteCards()));
                sections.add(createSectionHeader("📦 STOCK PRODUITS FINIS"));
                sections.add(createCardRow(getSpfCards()));
                break;

            case "RECEPTION":
                sections.add(createSectionHeader("🚚 RÉCEPTION"));
                sections.add(createCardRow(getReceptionCards()));
                break;

            case "LABORATOIRE":
                sections.add(createSectionHeader("🔬 LABORATOIRE"));
                sections.add(createCardRow(getLabCards()));
                break;

            case "SMP":
                sections.add(createSectionHeader("📦 STOCK MATIÈRE PREMIÈRE"));
                sections.add(createCardRow(getSmpCards()));
                break;

            case "PRODUCTION":
                sections.add(createSectionHeader("🏭 PRODUCTION"));
                sections.add(createCardRow(getProductionCards()));
                break;

            case "COMMERCIAL":
                sections.add(createSectionHeader("👥 COMMERCIAL"));
                sections.add(createCardRow(getCommercialCards()));
                break;

            case "ACHAT":
                sections.add(createSectionHeader("🛒 ACHATS"));
                sections.add(createCardRow(getAchatCards()));
                break;

            case "COMPTABILITE":
                sections.add(createSectionHeader("💰 COMPTABILITÉ"));
                sections.add(createCardRow(getComptabiliteCards()));
                break;

            case "SPF":
                sections.add(createSectionHeader("📦 STOCK PRODUITS FINIS"));
                sections.add(createCardRow(getSpfCards()));
                break;

            default:
                sections.add(createSectionHeader("📊 CONSULTATION"));
                sections.add(createCardRow(getConsultantCards()));
                break;
        }

        return sections;
    }

    // ==================== ADMIN SECTION ====================
    private Node createAdminSection() {
        return createCardRow(Arrays.asList(
                card("👥", "Employés", "Gestion du personnel", "/com/giplait/fxml/employee_list.fxml", "#6b46c1")
        ));
    }

    // ==================== SERVICE: RÉCEPTION ====================
    private List<DashboardCard> getReceptionCards() {
        return Arrays.asList(
                card("🥛", "Réception Lait Cru", "Enregistrer arrivage", "/com/giplait/fxml/milk_reception_list.fxml", "#27ae60"),
                card("📦", "Réception Marchandises", "Emballages, ingrédients", "/com/giplait/fxml/goods_reception_list.fxml", "#2980b9")
        );
    }

    // ==================== SERVICE: LABORATOIRE ====================
    private List<DashboardCard> getLabCards() {
        return Arrays.asList(
                card("🧪", "Analyses Laboratoire", "Analyser échantillons", "/com/giplait/fxml/lab_pending_analysis.fxml", "#8e44ad")
        );
    }

    // ==================== SERVICE: SMP ====================
    private List<DashboardCard> getSmpCards() {
        return Arrays.asList(
                card("✅", "Validation SMP", "Valider réceptions", "/com/giplait/fxml/smp_validation.fxml", "#27ae60"),
                card("📊", "Stock MP", "Gérer matières premières", "/com/giplait/fxml/smp_stock.fxml", "#3498db"),
                card("📝", "Demandes Production", "Traiter demandes", "/com/giplait/fxml/supply_request_list.fxml", "#e67e22"),
                card("🛒", "Demande Achat", "Commander MP", "/com/giplait/fxml/purchase_request_form.fxml", "#e74c3c")
        );
    }

    // ==================== SERVICE: PRODUCTION ====================
    private List<DashboardCard> getProductionCards() {
        return Arrays.asList(
                card("⚙️", "Lignes Production", "Lait, Yaourt, Crème, Fromage", "/com/giplait/fxml/production_lines.fxml", "#d35400"),
                card("📝", "Demander MP", "Approvisionnement", "/com/giplait/fxml/supply_request_form.fxml", "#e67e22"),
                card("📤", "Déclarer Production", "Ajouter produits finis", "/com/giplait/fxml/production_declaration_form.fxml", "#27ae60")
        );
    }

    // ==================== SERVICE: COMMERCIAL ====================
    private List<DashboardCard> getCommercialCards() {
        return Arrays.asList(
                card("👥", "Clients", "Gérer les clients", "/com/giplait/fxml/client_list.fxml", "#2980b9"),
                card("📋", "Commandes Clients", "Gérer les commandes", "/com/giplait/fxml/client_orders.fxml", "#8e44ad")
        );
    }

    // ==================== SERVICE: ACHAT ====================
    private List<DashboardCard> getAchatCards() {
        return Arrays.asList(
                card("🛒", "Demandes d'Achat", "Étudier et allouer", "/com/giplait/fxml/achat_dashboard.fxml", "#c0392b"),
                card("🏭", "Fournisseurs", "Gérer les fournisseurs", "/com/giplait/fxml/supplier_list.fxml", "#16a085")
        );
    }

    // ==================== SERVICE: COMPTABILITÉ ====================
    private List<DashboardCard> getComptabiliteCards() {
        return Arrays.asList(
                card("💰", "Validation Financière", "Valider demandes", "/com/giplait/fxml/comptabilite_dashboard.fxml", "#1a5276")
        );
    }

    // ==================== SERVICE: SPF ====================
    private List<DashboardCard> getSpfCards() {
        return Arrays.asList(
                card("📦", "Stock PF", "Gérer produits finis", "/com/giplait/fxml/spf_stock.fxml", "#2ecc71"),
                card("🚚", "Expéditions", "Sorties stock", "/com/giplait/fxml/spf_stock.fxml", "#f39c12")
        );
    }

    // ==================== CONSULTANT ====================
    private List<DashboardCard> getConsultantCards() {
        return Arrays.asList(
                card("📊", "Stock MP", "Consulter matières premières", "/com/giplait/fxml/smp_stock.fxml", "#3498db"),
                card("📦", "Stock PF", "Consulter produits finis", "/com/giplait/fxml/spf_stock.fxml", "#2ecc71")
        );
    }

    // ==================== HELPER METHODS ====================

    private DashboardCard card(String icon, String title, String subtitle, String path, String color) {
        return new DashboardCard(icon, title, subtitle, path, color);
    }

    private Node createSectionHeader(String title) {
        Label header = new Label(title);
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2d3748; -fx-padding: 20 0 10 0;");
        return header;
    }

    private Node createCardRow(List<DashboardCard> cards) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(5, 0, 15, 0));

        for (DashboardCard card : cards) {
            row.getChildren().add(buildCard(card));
        }
        return row;
    }

    private Node buildCard(DashboardCard card) {
        VBox cardBox = new VBox(15);
        cardBox.setAlignment(Pos.CENTER);
        cardBox.setStyle("""
            -fx-background-color: white;
            -fx-padding: 25 30;
            -fx-min-width: 220px;
            -fx-border-radius: 16;
            -fx-background-radius: 16;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 10, 0, 0, 2);
            -fx-cursor: hand;
            """);

        // Icon with colored circle background
        Label icon = new Label(card.icon);
        icon.setStyle("-fx-font-size: 36px; -fx-padding: 0 0 5 0;");

        Label title = new Label(card.title);
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1a202c;");

        Label subtitle = new Label(card.subtitle);
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #718096;");
        subtitle.setWrapText(true);
        subtitle.setAlignment(Pos.CENTER);

        cardBox.getChildren().addAll(icon, title, subtitle);

        // Hover effect
        cardBox.setOnMouseEntered(e ->
                cardBox.setStyle(cardBox.getStyle() + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 4); -fx-translate-y: -3;")
        );
        cardBox.setOnMouseExited(e ->
                cardBox.setStyle(cardBox.getStyle().replace("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 4); -fx-translate-y: -3;",
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 10, 0, 0, 2);"))
        );

        cardBox.setOnMouseClicked(e -> navigationHandler.accept(card.fxmlPath));

        return cardBox;
    }

    private static class DashboardCard {
        final String icon;
        final String title;
        final String subtitle;
        final String fxmlPath;
        final String color;

        DashboardCard(String icon, String title, String subtitle, String fxmlPath, String color) {
            this.icon = icon;
            this.title = title;
            this.subtitle = subtitle;
            this.fxmlPath = fxmlPath;
            this.color = color;
        }
    }
    // Add this card to Admin section in DashboardBuilder
    private List<DashboardCard> getAdminCards() {
        return Arrays.asList(
                card("👥", "Employés", "Gestion du personnel", "/com/giplait/fxml/employee_list.fxml", "#6b46c1"),
                card("📄", "Bons & Documents", "Historique des bons générés", "/com/giplait/fxml/voucher_history.fxml", "#8e44ad")
        );
    }
}