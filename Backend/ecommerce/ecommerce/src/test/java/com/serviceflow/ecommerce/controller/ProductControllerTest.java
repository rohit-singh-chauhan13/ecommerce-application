package com.serviceflow.ecommerce.controller;

import com.serviceflow.ecommerce.model.Product;
import com.serviceflow.ecommerce.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private Product product;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        product = new Product();
        product.setProductId(1);
        product.setName("Laptop");
        product.setDescription("Gaming Laptop");
        product.setPrice(1500.0);
        product.setStockQuantity(10);
        product.setCategory("Electronics");
        product.setImageUrl("laptop.jpg");
    }

    // ---------- GET ALL PRODUCTS ----------
    @SuppressWarnings("unchecked")
    @Test
    void testGetAllProducts_success() {
        when(productService.getAllProducts()).thenReturn(Arrays.asList(product));

        Object response = productController.getAllProducts();
        assertTrue(response instanceof List);

        List<Product> products = (List<Product>) response;
        assertEquals(1, products.size());
        assertEquals("Laptop", products.get(0).getName());

        verify(productService, times(1)).getAllProducts();
    }

    @Test
    void testGetAllProducts_empty() {
        when(productService.getAllProducts()).thenReturn(Collections.emptyList());

        Object response = productController.getAllProducts();
        assertTrue(response instanceof String);
        assertEquals("No products available!", response);
    }

    // ---------- GET PRODUCT BY ID ----------
    @Test
    void testGetProductById_success() {
        when(productService.getProductById(1)).thenReturn(product);

        Object response = productController.getProductById(1);
        assertTrue(response instanceof Product);
        Product result = (Product) response;
        assertEquals("Laptop", result.getName());
    }

    @Test
    void testGetProductById_invalidId() {
        Object response = productController.getProductById(-1);
        assertEquals("Invalid product ID!", response);
        verify(productService, never()).getProductById(anyInt());
    }

    @Test
    void testGetProductById_notFound() {
        when(productService.getProductById(99)).thenReturn(null);

        Object response = productController.getProductById(99);
        assertEquals("Product with ID 99 does not exist!", response);
    }

    // ---------- ADD PRODUCT ----------
    @Test
    void testAddProduct_success() {
        when(productService.addProduct(product)).thenReturn(product);

        Object response = productController.addProduct(product);
        assertTrue(response instanceof Product);
        Product saved = (Product) response;
        assertEquals("Laptop", saved.getName());
    }

    @Test
    void testAddProduct_invalidName() {
        product.setName("");
        Object response = productController.addProduct(product);
        assertEquals("Product name cannot be empty!", response);
    }

    @Test
    void testAddProduct_negativePrice() {
        product.setPrice(-10);
        Object response = productController.addProduct(product);
        assertEquals("Product price cannot be negative!", response);
    }

    @Test
    void testAddProduct_negativeStock() {
        product.setStockQuantity(-5);
        Object response = productController.addProduct(product);
        assertEquals("Stock quantity cannot be negative!", response);
    }

    @Test
    void testAddProduct_emptyCategory() {
        product.setCategory("");
        Object response = productController.addProduct(product);
        assertEquals("Product category cannot be empty!", response);
    }

    // ---------- UPDATE PRODUCT ----------
    @Test
    void testUpdateProduct_success() {
        when(productService.updateProduct(any(Product.class))).thenReturn(product);

        Object response = productController.updateProduct(1, product);
        assertTrue(response instanceof Product);
        Product updated = (Product) response;
        assertEquals(1500.0, updated.getPrice());
    }

    @Test
    void testUpdateProduct_invalidId() {
        Object response = productController.updateProduct(-1, product);
        assertEquals("Invalid product ID!", response);
    }

    @Test
    void testUpdateProduct_invalidPrice() {
        product.setPrice(0);
        Object response = productController.updateProduct(1, product);
        assertEquals("Price should be greater than 0!", response);
    }

    @Test
    void testUpdateProduct_negativeStock() {
        product.setStockQuantity(-3);
        Object response = productController.updateProduct(1, product);
        assertEquals("Stock quantity cannot be negative!", response);
    }

    @Test
    void testUpdateProduct_emptyCategory() {
        product.setCategory(" ");
        Object response = productController.updateProduct(1, product);
        assertEquals("Product category cannot be empty!", response);
    }

    @Test
    void testUpdateProduct_notFound() {
        when(productService.updateProduct(any(Product.class))).thenReturn(null);

        Object response = productController.updateProduct(1, product);
        assertEquals("Product with ID 1 does not exist!", response);
    }

    // ---------- DELETE PRODUCT ----------
    @Test
    void testDeleteProduct_success() {
        doNothing().when(productService).deleteProduct(1);

        String result = productController.deleteProduct(1);
        assertEquals("Product with ID 1 deleted successfully!", result);
        verify(productService, times(1)).deleteProduct(1);
    }

    @Test
    void testDeleteProduct_invalidId() {
        String result = productController.deleteProduct(0);
        assertEquals("Invalid product ID! Please provide a positive number.", result);
        verify(productService, never()).deleteProduct(anyInt());
    }

    @Test
    void testDeleteProduct_exception() {
        doThrow(new RuntimeException("DB error")).when(productService).deleteProduct(1);

        String result = productController.deleteProduct(1);
        assertEquals("Something went wrong while deleting the product. Please try again!", result);
    }
}
