package com.ecommerce.product.service;

import com.ecommerce.product.dto.CreateProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.exception.ProductAlreadyExistsException;
import com.ecommerce.product.exception.ProductNotFoundException;
import com.ecommerce.product.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        Product oldProduct = productRepository.findByName(request.name());
        if (oldProduct != null) {
            throw new ProductAlreadyExistsException(
                    "A product with the same name already exists"
            );
        }

        Product product = new Product();
        product.setName(request.name());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());

        Product savedProduct = productRepository.save(product);
        return toResponse(savedProduct);
    }

    public ProductResponse getProductByName(String name) {
        Product product = productRepository.findByName(name);
        if (product == null) {
            throw new ProductNotFoundException("Product with name " + name + " does not exist");
        }
        return toResponse(product);
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            throw new ProductNotFoundException("Product with id " + id + " does not exist");
        }
        return toResponse(product);
    }

    public List<ProductResponse> getProducts() {
        return productRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getQuantity()
        );
    }
    @Transactional
    public void updateProduct(Long id, CreateProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product with id " + id + " does not exist"
                ));

        Product existingName = productRepository.findByName(request.name());
        if (existingName != null && !existingName.getId().equals(id)) {
            throw new ProductAlreadyExistsException(
                    "A product with the same name already exists"
            );
        }

        product.setName(request.name());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        productRepository.save(product);
    }
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product with id " + id + " does not exist"
                ));
        productRepository.delete(product);
    }
}
