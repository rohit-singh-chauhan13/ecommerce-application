package com.serviceflow.ecommerce.service;

import com.serviceflow.ecommerce.model.Product;
import com.serviceflow.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.InputMismatchException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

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

    // ----------- getAllProducts Tests -----------
    @Test
    void testGetAllProductsSuccess() {
        when(productRepository.findAll()).thenReturn(Arrays.asList(product));

        List<Product> products = productService.getAllProducts();
        assertEquals(1, products.size());
        assertEquals("Laptop", products.get(0).getName());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void testGetAllProductsEmptyList() {
        when(productRepository.findAll()).thenReturn(Collections.emptyList());

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> productService.getAllProducts());
        assertEquals("No products available in the store", ex.getMessage());
    }

    // ----------- getProductById Tests -----------
    @Test
    void testGetProductByIdSuccess() {
        when(productRepository.findById(1)).thenReturn(product);

        Product result = productService.getProductById(1);
        assertEquals("Laptop", result.getName());
        verify(productRepository, times(1)).findById(1);
    }

    @Test
    void testGetProductByIdInvalidId() {
        InputMismatchException ex = assertThrows(InputMismatchException.class,
                () -> productService.getProductById(-1));
        assertTrue(ex.getMessage().contains("Product ID must be between 1 and"));
    }

    @Test
    void testGetProductByIdNotFound() {
        when(productRepository.findById(2)).thenReturn(null);

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> productService.getProductById(2));
        assertEquals("Product with ID 2 does not exist", ex.getMessage());
    }

    // ----------- addProduct Tests -----------
    @Test
    void testAddProductSuccess() {
        when(productRepository.save(product)).thenReturn(1);
        Product saved = productService.addProduct(product);

        assertEquals("Laptop", saved.getName());
        verify(productRepository, times(1)).save(product);
    }

    @Test
    void testAddProductEmptyName() {
        product.setName("  ");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(product));
        assertEquals("Product name cannot be empty", ex.getMessage());
    }

    @Test
    void testAddProductNegativePrice() {
        product.setPrice(-10);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(product));
        assertTrue(ex.getMessage().contains("Price must be between 0"));
    }

    @Test
    void testAddProductNegativeStock() {
        product.setStockQuantity(-5);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(product));
        assertTrue(ex.getMessage().contains("Stock quantity must be between 0"));
    }

    @Test
    void testAddProductEmptyCategory() {
        product.setCategory("   ");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(product));
        assertEquals("Product category cannot be empty", ex.getMessage());
    }

    // ----------- updateProduct Tests -----------
    @Test
    void testUpdateProductSuccess() {
        when(productRepository.findById(1)).thenReturn(product);
        when(productRepository.update(product)).thenReturn(1);

        Product updated = productService.updateProduct(product);
        assertEquals("Laptop", updated.getName());
        verify(productRepository, times(1)).update(product);
    }

    @Test
    void testUpdateProductInvalidId() {
        product.setProductId(0);
        InputMismatchException ex = assertThrows(InputMismatchException.class,
                () -> productService.updateProduct(product));
        assertEquals("Product ID must be greater than 0", ex.getMessage());
    }

    @Test
    void testUpdateProductNotFound() {
        when(productRepository.findById(2)).thenReturn(null);
        product.setProductId(2);

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> productService.updateProduct(product));
        assertEquals("Cannot update. Product with ID 2 does not exist", ex.getMessage());
    }

    @Test
    void testUpdateProductInvalidPrice() {
        when(productRepository.findById(1)).thenReturn(product);
        product.setPrice(-100);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.updateProduct(product));
        assertTrue(ex.getMessage().contains("Price must be between 0"));
    }

    @Test
    void testUpdateProductInvalidStock() {
        when(productRepository.findById(1)).thenReturn(product);
        product.setStockQuantity(-5);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.updateProduct(product));
        assertTrue(ex.getMessage().contains("Stock quantity must be between 0"));
    }

    @Test
    void testUpdateProductEmptyCategory() {
        when(productRepository.findById(1)).thenReturn(product);
        product.setCategory("   ");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.updateProduct(product));
        assertEquals("Product category cannot be empty", ex.getMessage());
    }

    // ----------- deleteProduct Tests -----------
    @Test
    void testDeleteProductSuccess() {
        when(productRepository.findById(1)).thenReturn(product);
        when(productRepository.delete(1)).thenReturn(1);

        productService.deleteProduct(1);
        verify(productRepository, times(1)).delete(1);
    }

    @Test
    void testDeleteProductInvalidId() {
        InputMismatchException ex = assertThrows(InputMismatchException.class,
                () -> productService.deleteProduct(0));
        assertEquals("Product ID must be greater than 0", ex.getMessage());
    }

    @Test
    void testDeleteProductNotFound() {
        when(productRepository.findById(2)).thenReturn(null);

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> productService.deleteProduct(2));
        assertEquals("Cannot delete. Product with ID 2 does not exist", ex.getMessage());
    }
}
