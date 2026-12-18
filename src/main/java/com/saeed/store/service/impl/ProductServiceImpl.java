package com.saeed.store.service.impl;

import com.saeed.store.dtos.CreateProductRequest;
import com.saeed.store.dtos.ProductDto;
import com.saeed.store.dtos.QuantityRequest;
import com.saeed.store.exception.BusinessRuleException;
import com.saeed.store.exception.DuplicateResourceException;
import com.saeed.store.exception.ResourceNotFoundException;
import com.saeed.store.model.Category;
import com.saeed.store.model.Product;
import com.saeed.store.model.Supplier;
import com.saeed.store.repository.CategoryRepository;
import com.saeed.store.repository.ProductRepository;
import com.saeed.store.repository.SupplierRepository;
import com.saeed.store.service.IProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements IProductService {

    private final ProductRepository repository;
    private final CategoryRepository categories;
    private final SupplierRepository suppliers;

    @Override
    public List<ProductDto> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toProductDto)
                .toList();
    }

    @Override
    public ProductDto findById(Long id) {
        return toProductDto(getProduct(id));
    }

    @Override
    @Transactional
    public ProductDto create(CreateProductRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("product name already exists");
        }

        Product product = new Product(
                request.name(),
                request.price(),
                request.stock(),
                getCategory(request.categoryId()),
                getSupplier(request.supplierId())
        );

        return toProductDto(repository.save(product));
    }

    @Override
    @Transactional
    public ProductDto update(Long id, CreateProductRequest request) {
        Product product = getProduct(id);

        if (repository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new DuplicateResourceException("product name already exists");
        }

        long oldPrice = product.getPrice();
        long newPrice = request.price();

        if (newPrice * 2 < oldPrice || newPrice * 2 > oldPrice * 3) {
            throw new BusinessRuleException(
                    "price cannot increase or decrease by more than 50% in one update"
            );
        }

        product.setName(request.name());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCategory(getCategory(request.categoryId()));
        product.setSupplier(getSupplier(request.supplierId()));

        return toProductDto(product);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(getProduct(id));
    }

    @Override
    @Transactional
    public ProductDto sell(Long id, QuantityRequest request) {
        Product product = getProduct(id);

        if (request.quantity() > product.getStock()) {
            throw new BusinessRuleException(
                    "cannot sell " + request.quantity()
                            + " units; only " + product.getStock() + " are available"
            );
        }

        product.setStock(product.getStock() - request.quantity());

        return toProductDto(product);
    }

    @Override
    @Transactional
    public ProductDto restock(Long id, QuantityRequest request) {
        Product product = getProduct(id);
        product.setStock(product.getStock() + request.quantity());

        return toProductDto(product);
    }





    // -------------------------------------------
    private Product getProduct(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "product " + id + " not found"
                ));
    }

    private Category getCategory(Long id) {
        return categories.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "category " + id + " not found"
                ));
    }

    private Supplier getSupplier(Long id) {
        return suppliers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "supplier " + id + " not found"
                ));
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
