package com.saeed.store.repository;

import com.saeed.store.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    boolean existsByCategoryId(Long id);

    boolean existsBySupplierId(Long id);

    List<Product> findByCategoryId(Long id);

    List<Product> findBySupplierId(Long id);
}
