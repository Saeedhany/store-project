package com.saeed.store.service;

import com.saeed.store.dtos.CreateSupplierRequest;
import com.saeed.store.dtos.ProductDto;
import com.saeed.store.dtos.SupplierDto;

import java.util.List;

public interface ISupplierService {

    List<SupplierDto> findAll();

    SupplierDto findById(Long id);

    SupplierDto create(CreateSupplierRequest request);

    SupplierDto update(Long id, CreateSupplierRequest request);

    void delete(Long id);

    List<ProductDto> findProducts(Long id);
}
