package com.giplait.inventory.application.dto;

import com.giplait.inventory.domain.model.Client;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ClientDTO {
    private Long id;
    private String code;
    private String name;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private String city;
    private String zipCode;
    private String country;
    private String taxNumber;
    private String paymentTerms;
    private BigDecimal creditLimit;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ClientDTO() {}

    public ClientDTO(Client client) {
        this.id = client.getId();
        this.code = client.getCode();
        this.name = client.getName();
        this.contactPerson = client.getContactPerson();
        this.phone = client.getPhone();
        this.email = client.getEmail();
        this.address = client.getAddress();
        this.city = client.getCity();
        this.zipCode = client.getZipCode();
        this.country = client.getCountry();
        this.taxNumber = client.getTaxNumber();
        this.paymentTerms = client.getPaymentTerms();
        this.creditLimit = client.getCreditLimit();
        this.active = client.isActive();
        this.createdAt = client.getCreatedAt();
        this.updatedAt = client.getUpdatedAt();
    }

    public Client toClient() {
        Client client = new Client(this.code, this.name);
        client.setId(this.id);
        client.setContactPerson(this.contactPerson);
        client.setPhone(this.phone);
        client.setEmail(this.email);
        client.setAddress(this.address);
        client.setCity(this.city);
        client.setZipCode(this.zipCode);
        client.setCountry(this.country);
        client.setTaxNumber(this.taxNumber);
        client.setPaymentTerms(this.paymentTerms);
        client.setCreditLimit(this.creditLimit);
        client.setActive(this.active);
        return client;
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

    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getTaxNumber() { return taxNumber; }
    public void setTaxNumber(String taxNumber) { this.taxNumber = taxNumber; }

    public String getPaymentTerms() { return paymentTerms; }
    public void setPaymentTerms(String paymentTerms) { this.paymentTerms = paymentTerms; }

    public BigDecimal getCreditLimit() { return creditLimit; }
    public void setCreditLimit(BigDecimal creditLimit) { this.creditLimit = creditLimit; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}