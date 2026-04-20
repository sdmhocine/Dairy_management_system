package com.giplait.inventory.application.service.security;

import com.giplait.inventory.domain.model.User;

public interface PermissionService {

    boolean canReceiveStock();
    boolean canIssueStock();
    boolean canViewStock();
    boolean canModifyStock();

    boolean canPerformLabAnalysis();
    boolean canValidateLabAnalysis();

    boolean canValidateSmp();

    boolean canManageSuppliers();
    boolean canManageClients();
    boolean canManageProducts();

    boolean canCreatePurchaseRequest();
    boolean canApprovePurchaseRequest();

    boolean canManageProduction();

    boolean isAdmin();
    boolean isReception();
    boolean isLabTechnician();
    boolean isSmpManager();

    User getCurrentUser();
    String getCurrentUserRole();
    String getCurrentUserFullName();
    Integer getCurrentUserId();
}