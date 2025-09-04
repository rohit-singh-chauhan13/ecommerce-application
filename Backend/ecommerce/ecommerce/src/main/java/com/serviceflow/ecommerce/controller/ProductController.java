package com.serviceflow.ecommerce.controller;

import com.serviceflow.ecommerce.model.Product;
import com.serviceflow.ecommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@CrossOrigin
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Object getAllProducts() {
        List<Product> products = productService.getAllProducts();
        if (products.isEmpty()) {
            return "No products available!";
        }
        return products;
    }
    
    @GetMapping("/{id}")
    public Object getProductById(@PathVariable("id") int id) {
        if (id < 0) {
            return "Invalid product ID!";
        }
        Product product = productService.getProductById(id);
        if (product == null) {
            return "Product with ID " + id + " does not exist!";
        }
        return product;
    }

    @PostMapping
    public Object addProduct(@RequestBody Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            return "Product name cannot be empty!";
        }
        if (product.getPrice() < 0) {
            return "Product price cannot be negative!";
        }
        if (product.getStockQuantity() < 0) {
            return "Stock quantity cannot be negative!";
        }
        if (product.getCategory() == null || product.getCategory().trim().isEmpty()) {
            return "Product category cannot be empty!";
        }

        return productService.addProduct(product);
    }

    @PutMapping("/{id}")
    public Object updateProduct(@PathVariable("id") int id, @RequestBody Product product) {
        if (id < 0) {
            return "Invalid product ID!";
        }
        if (product.getPrice() <= 0) {
            return "Price should be greater than 0!";
        }
        if (product.getStockQuantity() < 0) {
            return "Stock quantity cannot be negative!";
        }
        if (product.getCategory() == null || product.getCategory().trim().isEmpty()) {
            return "Product category cannot be empty!";
        }

        product.setProductId(id);
        Product updatedProduct = productService.updateProduct(product);
        if (updatedProduct == null) {
            return "Product with ID " + id + " does not exist!";
        }
        return updatedProduct;
    }


    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable("id") int id) {
        try {
            if (id <= 0) {
                return "Invalid product ID! Please provide a positive number.";
            }
            productService.deleteProduct(id);  // void, just call it
            return "Product with ID " + id + " deleted successfully!";
        } catch (Exception e) {
            return "Something went wrong while deleting the product. Please try again!";
        }
    }

}
