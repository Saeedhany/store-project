package com.saeed.store.service.impl;

import com.saeed.store.dtos.CategoryDto;
import com.saeed.store.dtos.CreateCategoryRequest;
import com.saeed.store.dtos.ProductDto;
import com.saeed.store.exception.DuplicateResourceException;
import com.saeed.store.exception.RelatedResourceException;
import com.saeed.store.exception.ResourceNotFoundException;
import com.saeed.store.model.Category;
import com.saeed.store.model.Product;
import com.saeed.store.repository.CategoryRepository;
import com.saeed.store.repository.ProductRepository;
import com.saeed.store.service.ICategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements ICategoryService {

    private final CategoryRepository repository;
    private final ProductRepository products;

    @Override
    public List<CategoryDto> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toCategoryDto)
                .toList();
    }

    @Override
    public CategoryDto findById(Long id) {
        return toCategoryDto(getCategory(id));
    }

    @Override
    @Transactional
    public CategoryDto create(CreateCategoryRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("category name already exists");
        }

        Category category = new Category(request.name());
        return toCategoryDto(repository.save(category));
    }

    @Override
    @Transactional
    public CategoryDto update(Long id, CreateCategoryRequest request) {
        Category category = getCategory(id);

        if (repository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new DuplicateResourceException("category name already exists");
        }

        category.setName(request.name());

        return toCategoryDto(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = getCategory(id);

        if (products.existsByCategoryId(id)) {
            throw new RelatedResourceException(
                    "cannot delete category while it has products"
            );
        }

        repository.delete(category);
    }

    @Override
    public List<ProductDto> findProducts(Long id) {
        getCategory(id);

        return products.findByCategoryId(id)
                .stream()
                .map(this::toProductDto)
                .toList();
    }




    //--------------------------------
    private Category getCategory(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "category " + id + " not found"
                ));
    }

    private CategoryDto toCategoryDto(Category category) {
        List<Product> categoryProducts = products.findByCategoryId(category.getId());

        return new CategoryDto(
                category.getId(),
                category.getName(),
                categoryProducts.size()
        );
    }

    private ProductDto toProductDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getSupplier().getId(),
                product.getSupplier().getName()
        );
    }
}
