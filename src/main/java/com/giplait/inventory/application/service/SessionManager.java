package com.giplait.inventory.application.service;

import com.giplait.inventory.domain.model.User;

public class SessionManager {

    private static final ThreadLocal<User> currentUser = new ThreadLocal<>();

    public static void login(User user) {
        currentUser.set(user);
        System.out.println("✅ Utilisateur connecté: " + user.getUsername() + " (" + user.getRole().getLabel() + ")");
    }

    public static void logout() {
        User user = currentUser.get();
        if (user != null) {
            System.out.println("👋 Utilisateur déconnecté: " + user.getUsername());
        }
        currentUser.remove();
    }

    public static User getCurrentUser() {
        return currentUser.get();
    }

    public static boolean isLoggedIn() {
        return currentUser.get() != null;
    }

    public static Integer getCurrentUserId() {
        User user = currentUser.get();
        return user != null ? user.getId() : null;
    }

    public static String getCurrentUserFullName() {
        User user = currentUser.get();
        return user != null ? user.getFullName() : "Utilisateur inconnu";
    }

    public static String getCurrentUserRole() {
        User user = currentUser.get();
        return user != null ? user.getRole().name() : "ANONYMOUS";
    }

    // ========== ROLE CHECKS ==========

    public static boolean isAdmin() {
        User user = getCurrentUser();
        return user != null && user.isAdmin();
    }

    public static boolean isReception() {
        User user = getCurrentUser();
        return user != null && user.isReception();
    }

    public static boolean isLaboratoire() {
        User user = getCurrentUser();
        return user != null && user.isLaboratoire();
    }

    public static boolean isSmp() {
        User user = getCurrentUser();
        return user != null && user.isSmp();
    }

    public static boolean isAchat() {
        User user = getCurrentUser();
        return user != null && user.isAchat();
    }

    public static boolean isProduction() {
        User user = getCurrentUser();
        return user != null && user.isProduction();
    }

    public static boolean isCommercial() {
        User user = getCurrentUser();
        return user != null && user.isCommercial();
    }

    public static boolean isSpf() {
        User user = getCurrentUser();
        return user != null && user.isSpf();
    }

    public static boolean isComptabilite() {
        User user = getCurrentUser();
        return user != null && user.isComptabilite();
    }

    public static boolean isConsultant() {
        User user = getCurrentUser();
        return user != null && user.isConsultant();
    }

    // ========== PERMISSION CHECKS ==========

    public static boolean canReceiveLait() {
        User user = getCurrentUser();
        return user != null && user.canReceiveLait();
    }

    public static boolean canReceiveMarchandises() {
        User user = getCurrentUser();
        return user != null && user.canReceiveMarchandises();
    }

    public static boolean canPerformLabAnalysis() {
        User user = getCurrentUser();
        return user != null && user.canPerformLabAnalysis();
    }

    public static boolean canValidateLabAnalysis() {
        User user = getCurrentUser();
        return user != null && user.canValidateLabAnalysis();
    }

    public static boolean canValidateSmp() {
        User user = getCurrentUser();
        return user != null && user.canValidateSmp();
    }

    public static boolean canManageStockMP() {
        User user = getCurrentUser();
        return user != null && user.canManageStockMP();
    }

    public static boolean canManageStockPF() {
        User user = getCurrentUser();
        return user != null && user.canManageStockPF();
    }

    public static boolean canViewStockMP() {
        User user = getCurrentUser();
        return user != null && user.canViewStockMP();
    }

    public static boolean canViewStockPF() {
        User user = getCurrentUser();
        return user != null && user.canViewStockPF();
    }

    public static boolean canCreatePurchaseRequest() {
        User user = getCurrentUser();
        return user != null && user.canCreatePurchaseRequest();
    }

    public static boolean canApprovePurchaseRequest() {
        User user = getCurrentUser();
        return user != null && user.canApprovePurchaseRequest();
    }

    public static boolean canManageSuppliers() {
        User user = getCurrentUser();
        return user != null && user.canManageSuppliers();
    }

    public static boolean canManageClients() {
        User user = getCurrentUser();
        return user != null && user.canManageClients();
    }

    public static boolean canManageProducts() {
        User user = getCurrentUser();
        return user != null && user.canManageProducts();
    }

    public static boolean canManageProduction() {
        User user = getCurrentUser();
        return user != null && user.canManageProduction();
    }

    public static boolean canIssueStockPF() {
        User user = getCurrentUser();
        return user != null && user.canIssueStockPF();
    }

    public static boolean canView() {
        User user = getCurrentUser();
        return user != null && user.canView();
    }

    public static boolean canModify() {
        User user = getCurrentUser();
        return user != null && user.canModify();
    }

    public static boolean canRecordLoss() {
        return canManageStockMP() || isAdmin() || isProduction();
    }

    // Alias for backward compatibility
    public static boolean isDistributor() {
        return isSpf() || isCommercial();
    }

    public static boolean isProductionManager() {
        return isProduction();
    }



    // Legacy compatibility methods
    public static boolean canReceiveStock() { return canReceiveLait() || canReceiveMarchandises(); }
    public static boolean canManageMovements() { return canManageStockMP() || canManageStockPF(); }
}