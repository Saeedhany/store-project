package com.saeed.store.controller;

import com.saeed.store.dtos.CreateSupplierRequest;
import com.saeed.store.dtos.ProductDto;
import com.saeed.store.dtos.SupplierDto;
import com.saeed.store.service.ISupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final ISupplierService service;

    @GetMapping
    public List<SupplierDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public SupplierDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<SupplierDto> create(
            @Valid @RequestBody CreateSupplierRequest request
    ) {
        SupplierDto supplier = service.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(supplier);
    }

    @PutMapping("/{id}")
    public SupplierDto update(
            @PathVariable Long id,
            @Valid @RequestBody CreateSupplierRequest request
    ) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/{id}/products")
    public List<ProductDto> findProducts(@PathVariable Long id) {
        return service.findProducts(id);
    }
}
