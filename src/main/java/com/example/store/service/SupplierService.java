package com.example.store.service;

import com.example.store.dto.SupplierRequest;
import com.example.store.dto.SupplierResponse;
import com.example.store.exception.ConflictException;
import com.example.store.exception.NotFoundException;
import com.example.store.model.Supplier;
import com.example.store.repository.ProductRepository;
import com.example.store.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public SupplierService(SupplierRepository supplierRepository, ProductRepository productRepository) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<SupplierResponse> getAll() {
        return supplierRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SupplierResponse getById(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public SupplierResponse create(SupplierRequest r) {
        if (supplierRepository.existsByNameIgnoreCase(r.name())) {
            throw new ConflictException("Supplier with name '" + r.name() + "' already exists");
        }
        return toResponse(supplierRepository.save(new Supplier(r.name(), r.phone(), r.city())));
    }

    @Transactional
    public SupplierResponse update(Long id, SupplierRequest r) {
        Supplier s = find(id);
        if (supplierRepository.existsByNameIgnoreCaseAndIdNot(r.name(), id)) {
            throw new ConflictException("Supplier with name '" + r.name() + "' already exists");
        }
        s.setName(r.name());
        s.setPhone(r.phone());
        s.setCity(r.city());
        return toResponse(supplierRepository.save(s));
    }

    @Transactional
    public void delete(Long id) {
        Supplier s = find(id);
        if (productRepository.existsBySupplierId(id)) {
            throw new ConflictException("Cannot delete supplier: it still has products");
        }
        supplierRepository.delete(s);
    }

    private Supplier find(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Supplier " + id + " not found"));
    }

    private SupplierResponse toResponse(Supplier s) {
        return new SupplierResponse(s.getId(), s.getName(), s.getPhone(), s.getCity());
    }
}