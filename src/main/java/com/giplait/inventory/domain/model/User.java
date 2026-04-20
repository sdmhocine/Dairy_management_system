package com.giplait.inventory.domain.model;

import java.time.LocalDateTime;

public class User {

    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private UserRole role;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    private String matricule;
    private String poste;
    private String service;

    public enum UserRole {
        ADMIN("Administrateur", "Accès complet à toutes les fonctionnalités"),
        RECEPTION("Réceptionnaire", "Réception lait cru et marchandises"),
        LABORATOIRE("Technicien Laboratoire", "Analyses qualité du lait"),
        SMP("Gestionnaire Stock MP", "Validation et gestion stock matière première"),
        ACHAT("Service Achats", "Demandes d'achat et commandes fournisseurs"),
        PRODUCTION("Responsable Production", "Gestion de la production"),
        COMMERCIAL("Agent Commercial", "Gestion des clients et commandes"),
        SPF("Gestionnaire Stock PF", "Gestion stock produits finis et expéditions"),
        COMPTABILITE("Comptabilité", "Validation financière et facturation"),
        CONSULTANT("Consultant", "Lecture seule - Consultation uniquement");

        private final String label;
        private final String description;

        UserRole(String label, String description) {
            this.label = label;
            this.description = description;
        }

        public String getLabel() { return label; }
        public String getDescription() { return description; }
    }

    public User() {}

    public User(int id, String username, String fullName, UserRole role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.active = true;
    }

    // ========== GETTERS & SETTERS ==========

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }

    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    // ========== ROLE CHECKING METHODS ==========

    public boolean isAdmin() { return role == UserRole.ADMIN; }
    public boolean isReception() { return role == UserRole.RECEPTION; }
    public boolean isLaboratoire() { return role == UserRole.LABORATOIRE; }
    public boolean isLabTechnician() { return role == UserRole.LABORATOIRE; } // Alias
    public boolean isSmp() { return role == UserRole.SMP; }
    public boolean isSmpManager() { return role == UserRole.SMP; } // Alias
    public boolean isAchat() { return role == UserRole.ACHAT; }
    public boolean isProduction() { return role == UserRole.PRODUCTION; }
    public boolean isCommercial() { return role == UserRole.COMMERCIAL; }
    public boolean isSpf() { return role == UserRole.SPF; }
    public boolean isComptabilite() { return role == UserRole.COMPTABILITE; }
    public boolean isConsultant() { return role == UserRole.CONSULTANT; }

    // ========== PERMISSION CHECKS ==========

    public boolean canReceiveLait() {
        return isAdmin() || isReception();
    }

    public boolean canReceiveMarchandises() {
        return isAdmin() || isReception();
    }

    public boolean canReceiveStock() {
        return canReceiveLait() || canReceiveMarchandises();
    }

    public boolean canPerformLabAnalysis() {
        return isAdmin() || isLaboratoire();
    }

    public boolean canValidateLabAnalysis() {
        return isAdmin() || isLaboratoire();
    }

    public boolean canValidateSmp() {
        return isAdmin() || isSmp();
    }

    public boolean canManageStockMP() {
        return isAdmin() || isSmp();
    }

    public boolean canManageStockPF() {
        return isAdmin() || isSpf() || isCommercial();
    }

    public boolean canViewStockMP() {
        return isAdmin() || isReception() || isSmp() || isProduction() || isLaboratoire() || isConsultant();
    }

    public boolean canViewStockPF() {
        return isAdmin() || isSpf() || isCommercial() || isProduction() || isConsultant();
    }

    public boolean canCreatePurchaseRequest() {
        return isAdmin() || isSmp() || isProduction() || isAchat();
    }

    public boolean canApprovePurchaseRequest() {
        return isAdmin() || isComptabilite();
    }

    public boolean canManageSuppliers() {
        return isAdmin() || isAchat();
    }

    public boolean canManageClients() {
        return isAdmin() || isCommercial();
    }

    public boolean canManageProducts() {
        return isAdmin();
    }

    public boolean canManageProduction() {
        return isAdmin() || isProduction();
    }

    public boolean canIssueStockPF() {
        return isAdmin() || isSpf() || isCommercial();
    }

    public boolean canIssueStock() {
        return canIssueStockPF();
    }

    public boolean canView() {
        return true;
    }

    public boolean canModify() {
        return isAdmin() || isSmp() || isAchat() || isCommercial() || isSpf();
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role=" + role +
                ", active=" + active +
                '}';
    }
}