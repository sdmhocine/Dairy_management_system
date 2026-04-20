package com.giplait.inventory.domain.repository;

import com.giplait.inventory.domain.model.Client;

import java.util.List;
import java.util.Optional;

public interface ClientRepository {

    // CRUD de base
    Client save(Client client);
    Optional<Client> findById(Long id);
    Optional<Client> findByCode(String code);
    List<Client> findAll();
    List<Client> findAllActive();
    void delete(Long id);
    boolean existsByCode(String code);
    long count();

    // Requêtes métier
    List<Client> findByName(String name);
}