package com.giplait.inventory.application.dto;

import com.giplait.inventory.domain.model.Supplier;
import java.time.LocalDateTime;

public class SupplierDTO {

    private Long id;
    private String code;
    private String name;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private String city;
    private String country;
    private String taxNumber;
    private String paymentTerms;
    private Integer leadTimeDays;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SupplierDTO() {}

    public SupplierDTO(Supplier supplier) {
        this.id = supplier.getId();
        this.code = supplier.getCode();
        this.name = supplier.getName();
        this.contactPerson = supplier.getContactPerson();
        this.phone = supplier.getPhone();
        this.email = supplier.getEmail();
        this.address = supplier.getAddress();
        this.city = supplier.getCity();
        this.country = supplier.getCountry();
        this.taxNumber = supplier.getTaxNumber();
        this.paymentTerms = supplier.getPaymentTerms();
        this.leadTimeDays = supplier.getLeadTimeDays();
        this.active = supplier.isActive();
        this.createdAt = supplier.getCreatedAt();
        this.updatedAt = supplier.getUpdatedAt();
    }

    public Supplier toSupplier() {
        Supplier supplier = new Supplier(this.code, this.name);
        supplier.setId(this.id);
        supplier.setContactPerson(this.contactPerson);
        supplier.setPhone(this.phone);
        supplier.setEmail(this.email);
        supplier.setAddress(this.address);
        supplier.setCity(this.city);
        supplier.setCountry(this.country);
        supplier.setTaxNumber(this.taxNumber);
        supplier.setPaymentTerms(this.paymentTerms);
        supplier.setLeadTimeDays(this.leadTimeDays);
        supplier.setActive(this.active);
        return supplier;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getTaxNumber() { return taxNumber; }
    public void setTaxNumber(String taxNumber) { this.taxNumber = taxNumber; }

    public String getPaymentTerms() { return paymentTerms; }
    public void setPaymentTerms(String paymentTerms) { this.paymentTerms = paymentTerms; }

    public Integer getLeadTimeDays() { return leadTimeDays; }
    public void setLeadTimeDays(Integer leadTimeDays) { this.leadTimeDays = leadTimeDays; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}