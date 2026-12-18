package com.saeed.store.controller;

import com.saeed.store.dtos.CreateProductRequest;
import com.saeed.store.dtos.ProductDto;
import com.saeed.store.dtos.QuantityRequest;
import com.saeed.store.service.IProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final IProductService service;

    @GetMapping
    public List<ProductDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ProductDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<ProductDto> create(
            @Valid @RequestBody CreateProductRequest request
    ) {
        ProductDto product = service.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @PutMapping("/{id}")
    public ProductDto update(
            @PathVariable Long id,
            @Valid @RequestBody CreateProductRequest request
    ) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/{id}/sell")
    public ProductDto sell(
            @PathVariable Long id,
            @Valid @RequestBody QuantityRequest request
    ) {
        return service.sell(id, request);
    }

    @PostMapping("/{id}/restock")
    public ProductDto restock(
            @PathVariable Long id,
            @Valid @RequestBody QuantityRequest request
    ) {
        return service.restock(id, request);
    }
}
