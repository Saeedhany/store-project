package com.saeed.store.service.impl;

import com.saeed.store.dtos.CreateSupplierRequest;
import com.saeed.store.dtos.ProductDto;
import com.saeed.store.dtos.SupplierDto;
import com.saeed.store.exception.DuplicateResourceException;
import com.saeed.store.exception.RelatedResourceException;
import com.saeed.store.exception.ResourceNotFoundException;
import com.saeed.store.model.Product;
import com.saeed.store.model.Supplier;
import com.saeed.store.repository.ProductRepository;
import com.saeed.store.repository.SupplierRepository;
import com.saeed.store.service.ISupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierServiceImpl implements ISupplierService {

    private final SupplierRepository repository;
    private final ProductRepository products;

    @Override
    public List<SupplierDto> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toSupplierDto)
                .toList();
    }

    @Override
    public SupplierDto findById(Long id) {
        return toSupplierDto(getSupplier(id));
    }

    @Override
    @Transactional
    public SupplierDto create(CreateSupplierRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("supplier name already exists");
        }

        Supplier supplier = new Supplier(
                request.name(),
                request.phone(),
                request.city()
        );

        return toSupplierDto(repository.save(supplier));
    }

    @Override
    @Transactional
    public SupplierDto update(Long id, CreateSupplierRequest request) {
        Supplier supplier = getSupplier(id);

        if (repository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new DuplicateResourceException("supplier name already exists");
        }

        supplier.setName(request.name());
        supplier.setPhone(request.phone());
        supplier.setCity(request.city());

        return toSupplierDto(supplier);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Supplier supplier = getSupplier(id);

        if (products.existsBySupplierId(id)) {
            throw new RelatedResourceException(
                    "cannot delete supplier while it has products"
            );
        }

        repository.delete(supplier);
    }

    @Override
    public List<ProductDto> findProducts(Long id) {
        getSupplier(id);

        return products.findBySupplierId(id)
                .stream()
                .map(this::toProductDto)
                .toList();
    }






    //-----------------------
    private Supplier getSupplier(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "supplier " + id + " not found"
                ));
    }

    private SupplierDto toSupplierDto(Supplier supplier) {
        return new SupplierDto(
                supplier.getId(),
                supplier.getName(),
                supplier.getPhone(),
                supplier.getCity()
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
