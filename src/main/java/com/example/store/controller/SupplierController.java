package com.example.store.controller;

import com.example.store.dto.ProductResponse;
import com.example.store.dto.SupplierRequest;
import com.example.store.dto.SupplierResponse;
import com.example.store.service.ProductService;
import com.example.store.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierService service;
    private final ProductService productService;

    public SupplierController(SupplierService service, ProductService productService) {
        this.service = service;
        this.productService = productService;
    }

    @GetMapping
    public List<SupplierResponse> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public SupplierResponse getById(@PathVariable Long id) { return service.getById(id); }

    @GetMapping("/{id}/products")
    public List<ProductResponse> products(@PathVariable Long id) {
        return productService.getBySupplier(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupplierResponse create(@Valid @RequestBody SupplierRequest request) { return service.create(request); }

    @PutMapping("/{id}")
    public SupplierResponse update(@PathVariable Long id, @Valid @RequestBody SupplierRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}