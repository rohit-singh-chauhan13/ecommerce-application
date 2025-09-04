package com.serviceflow.ecommerce.service;

import com.serviceflow.ecommerce.model.Product;
import com.serviceflow.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import java.util.InputMismatchException;
import java.util.NoSuchElementException;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // if list of products is empty show message 
    public List<Product> getAllProducts() {
        List<Product> products = productRepository.findAll();
        if (products == null || products.isEmpty()) {
            throw new NoSuchElementException("No products available in the store");
        }
        return products;
    }
    
    // id should be greater than 0 ,
    // id should be less than max of int value
    // if product not found should show message product with id not exist
    public Product getProductById(int productId) {
        if (productId <= 0 || productId > Integer.MAX_VALUE) {
            throw new InputMismatchException("Product ID must be between 1 and " + Integer.MAX_VALUE);
        }
        Product product = productRepository.findById(productId);
        if (product == null) {
            throw new NoSuchElementException("Product with ID " + productId + " does not exist");
        }
        return product;
    }
       
    
    // product name cannot be empty
    // product price cannot be negative and greater than int max
    // stock quantity can't be negative and greater than int max
    // product category can't be empty
    public Product addProduct(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }
        if (product.getPrice() < 0 || product.getPrice() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Price must be between 0 and " + Integer.MAX_VALUE);
        }
        if (product.getStockQuantity() < 0 || product.getStockQuantity() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Stock quantity must be between 0 and " + Integer.MAX_VALUE);
        }
        if (product.getCategory() == null || product.getCategory().trim().isEmpty()) {
            throw new IllegalArgumentException("Product category cannot be empty");
        }

        productRepository.save(product);
        return product;
    }
    
    // during update id should be greater than 0
    // price and stock quantity should be greater than 0
    // if product not exist so product can't be updated
    // product category can't be empty
    public Product updateProduct(Product product) {
        if (product.getProductId() <= 0) {
            throw new InputMismatchException("Product ID must be greater than 0");
        }
        Product existing = productRepository.findById(product.getProductId());
        if (existing == null) {
            throw new NoSuchElementException("Cannot update. Product with ID " + product.getProductId() + " does not exist");
        }
        if (product.getPrice() < 0 || product.getPrice() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Price must be between 0 and " + Integer.MAX_VALUE);
        }
        if (product.getStockQuantity() < 0 || product.getStockQuantity() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Stock quantity must be between 0 and " + Integer.MAX_VALUE);
        }
        if (product.getCategory() == null || product.getCategory().trim().isEmpty()) {
            throw new IllegalArgumentException("Product category cannot be empty");
        }

        productRepository.update(product);
        return product;
    }

    // product id>=0
    // if if product not exist so product can't be deleted
    public void deleteProduct(int productId) {
        if (productId <= 0) {
            throw new InputMismatchException("Product ID must be greater than 0");
        }
        Product existing = productRepository.findById(productId);
        if (existing == null) {
            throw new NoSuchElementException("Cannot delete. Product with ID " + productId + " does not exist");
        }
        productRepository.delete(productId);
    }
}
