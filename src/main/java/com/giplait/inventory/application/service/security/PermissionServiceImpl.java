package com.giplait.inventory.application.service.security;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.domain.model.User;

public class PermissionServiceImpl implements PermissionService {

    private static PermissionService instance;

    private PermissionServiceImpl() {}

    public static PermissionService getInstance() {
        if (instance == null) {
            instance = new PermissionServiceImpl();
        }
        return instance;
    }

    private User getCurrentUserOrThrow() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            throw new IllegalStateException("No authenticated user");
        }
        return user;
    }

    @Override
    public boolean canReceiveStock() {
        User user = getCurrentUserOrThrow();
        return user.canReceiveStock();
    }

    @Override
    public boolean canIssueStock() {
        User user = getCurrentUserOrThrow();
        return user.canIssueStock();
    }

    @Override
    public boolean canViewStock() {
        User user = getCurrentUserOrThrow();
        return user.canView();
    }

    @Override
    public boolean canModifyStock() {
        User user = getCurrentUserOrThrow();
        return user.canModify();
    }

    @Override
    public boolean canPerformLabAnalysis() {
        User user = getCurrentUserOrThrow();
        return user.canPerformLabAnalysis();
    }

    @Override
    public boolean canValidateLabAnalysis() {
        User user = getCurrentUserOrThrow();
        return user.canValidateLabAnalysis();
    }

    @Override
    public boolean canValidateSmp() {
        User user = getCurrentUserOrThrow();
        return user.canValidateSmp();
    }

    @Override
    public boolean canManageSuppliers() {
        User user = getCurrentUserOrThrow();
        return user.canManageSuppliers();
    }

    @Override
    public boolean canManageClients() {
        User user = getCurrentUserOrThrow();
        return user.canManageClients();
    }

    @Override
    public boolean canManageProducts() {
        User user = getCurrentUserOrThrow();
        return user.canManageProducts();
    }

    @Override
    public boolean canCreatePurchaseRequest() {
        User user = getCurrentUserOrThrow();
        return user.canCreatePurchaseRequest();
    }

    @Override
    public boolean canApprovePurchaseRequest() {
        User user = getCurrentUserOrThrow();
        return user.canApprovePurchaseRequest();
    }

    @Override
    public boolean canManageProduction() {
        User user = getCurrentUserOrThrow();
        return user.canManageProduction();
    }

    @Override
    public boolean isAdmin() {
        User user = getCurrentUserOrThrow();
        return user.isAdmin();
    }

    @Override
    public boolean isReception() {
        User user = getCurrentUserOrThrow();
        return user.isReception();
    }

    @Override
    public boolean isLabTechnician() {
        User user = getCurrentUserOrThrow();
        return user.isLabTechnician();
    }

    @Override
    public boolean isSmpManager() {
        User user = getCurrentUserOrThrow();
        return user.isSmpManager();
    }

    @Override
    public User getCurrentUser() {
        return SessionManager.getCurrentUser();
    }

    @Override
    public String getCurrentUserRole() {
        User user = getCurrentUser();
        return user != null ? user.getRole().name() : "ANONYMOUS";
    }

    @Override
    public String getCurrentUserFullName() {
        User user = getCurrentUser();
        return user != null ? user.getFullName() : "Utilisateur inconnu";
    }

    @Override
    public Integer getCurrentUserId() {
        User user = getCurrentUser();
        return user != null ? user.getId() : null;
    }
}