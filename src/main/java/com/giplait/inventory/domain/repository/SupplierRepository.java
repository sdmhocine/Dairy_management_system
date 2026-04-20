package com.giplait.inventory.domain.repository;

import com.giplait.inventory.domain.model.Supplier;
import java.util.List;
import java.util.Optional;

public interface SupplierRepository {

    Supplier save(Supplier supplier);
    Optional<Supplier> findById(Long id);
    Optional<Supplier> findByCode(String code);
    List<Supplier> findAll();
    List<Supplier> findAllActive();
    void delete(Long id);
    boolean existsByCode(String code);
    long count();
    List<Supplier> findByName(String name);
}