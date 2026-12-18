package com.saeed.store.service;

import com.saeed.store.dtos.CategoryDto;
import com.saeed.store.dtos.CreateCategoryRequest;
import com.saeed.store.dtos.ProductDto;

import java.util.List;

public interface ICategoryService {

    List<CategoryDto> findAll();

    CategoryDto findById(Long id);

    CategoryDto create(CreateCategoryRequest request);

    CategoryDto update(Long id, CreateCategoryRequest request);

    void delete(Long id);

    List<ProductDto> findProducts(Long id);
}
