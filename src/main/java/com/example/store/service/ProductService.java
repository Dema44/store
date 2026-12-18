package com.example.store.service;

import com.example.store.dto.ProductRequest;
import com.example.store.dto.ProductResponse;
import com.example.store.exception.ConflictException;
import com.example.store.exception.NotFoundException;
import com.example.store.model.Category;
import com.example.store.model.Product;
import com.example.store.model.Supplier;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductRepository;
import com.example.store.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {
        return productRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getByCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new NotFoundException("Category " + categoryId + " not found");
        }
        return productRepository.findByCategoryId(categoryId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getBySupplier(Long supplierId) {
        if (!supplierRepository.existsById(supplierId)) {
            throw new NotFoundException("Supplier " + supplierId + " not found");
        }
        return productRepository.findBySupplierId(supplierId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public ProductResponse create(ProductRequest r) {
        Category category = findCategory(r.categoryId());
        Supplier supplier = findSupplier(r.supplierId());
        if (productRepository.existsByNameIgnoreCase(r.name())) {
            throw new ConflictException("Product with name '" + r.name() + "' already exists");
        }
        Product p = new Product(r.name(), r.price(), r.stock(), category, supplier);
        return toResponse(productRepository.save(p));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest r) {
        Product p = find(id);
        Category category = findCategory(r.categoryId());
        Supplier supplier = findSupplier(r.supplierId());
        if (productRepository.existsByNameIgnoreCaseAndIdNot(r.name(), id)) {
            throw new ConflictException("Product with name '" + r.name() + "' already exists");
        }
        // Rule 3: price can't change by more than 50% (up or down) in one update
        long oldPrice = p.getPrice();
        long diff = Math.abs((long) r.price() - oldPrice);
        if (diff * 2 > oldPrice) {
            throw new ConflictException("Price cannot change by more than 50% at once (old price: "
                    + oldPrice + ", new price: " + r.price() + ")");
        }
        p.setName(r.name());
        p.setPrice(r.price());
        p.setStock(r.stock());
        p.setCategory(category);
        p.setSupplier(supplier);
        return toResponse(productRepository.save(p));
    }

    @Transactional
    public void delete(Long id) {
        productRepository.delete(find(id));
    }

    @Transactional
    public ProductResponse sell(Long id, int quantity) {
        Product p = find(id);
        if (quantity > p.getStock()) {
            throw new ConflictException("Not enough stock: requested " + quantity
                    + " but only " + p.getStock() + " available");
        }
        p.setStock(p.getStock() - quantity);
        return toResponse(productRepository.save(p));
    }

    @Transactional
    public ProductResponse restock(Long id, int quantity) {
        Product p = find(id);
        p.setStock(p.getStock() + quantity);
        return toResponse(productRepository.save(p));
    }

    private Product find(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    private Supplier findSupplier(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Supplier " + id + " not found"));
    }

    ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getStock(),
                p.getCategory().getId(), p.getCategory().getName(),
                p.getSupplier().getId(), p.getSupplier().getName());
    }
}