package com.saeed.store.service;

import com.saeed.store.dtos.CreateProductRequest;
import com.saeed.store.dtos.ProductDto;
import com.saeed.store.dtos.QuantityRequest;

import java.util.List;

public interface IProductService {

    List<ProductDto> findAll();

    ProductDto findById(Long id);

    ProductDto create(CreateProductRequest request);

    ProductDto update(Long id, CreateProductRequest request);

    void delete(Long id);

    ProductDto sell(Long id, QuantityRequest request);

    ProductDto restock(Long id, QuantityRequest request);
}
