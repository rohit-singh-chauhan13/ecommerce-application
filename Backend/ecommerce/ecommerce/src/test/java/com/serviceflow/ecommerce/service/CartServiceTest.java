package com.serviceflow.ecommerce.service;

import com.serviceflow.ecommerce.model.Cart;
import com.serviceflow.ecommerce.model.Product;
import com.serviceflow.ecommerce.repository.CartRepository;
import com.serviceflow.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartService cartService;

    private Cart cart;
    private Product product;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        product = new Product();
        product.setProductId(5);
        product.setPrice(100.0);

        cart = new Cart();
        cart.setId(1);
        cart.setUserId(10);
        cart.setProductId(5);
        cart.setQuantity(2);
    }

    // ----------- getCartItemsByUser Tests -----------
    @Test
    void testGetCartItemsByUserSuccess() {
        when(cartRepository.findByUserId(10)).thenReturn(Arrays.asList(cart));

        List<Cart> result = cartService.getCartItemsByUser(10);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getId());
        verify(cartRepository, times(1)).findByUserId(10);
    }

    @Test
    void testGetCartItemsByUserInvalidId() {
        InputMismatchException ex = assertThrows(InputMismatchException.class,
                () -> cartService.getCartItemsByUser(0));
        assertTrue(ex.getMessage().contains("User ID must be between 1"));
    }

    @Test
    void testGetCartItemsByUserNoItems() {
        when(cartRepository.findByUserId(10)).thenReturn(Collections.emptyList());

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> cartService.getCartItemsByUser(10));
        assertTrue(ex.getMessage().contains("No items found in the cart"));
    }

    // ----------- addToCart Tests -----------
    @Test
    void testAddToCartSuccess() {
        when(productRepository.findById(5)).thenReturn(product);
        when(cartRepository.save(cart)).thenReturn(1);

        Cart result = cartService.addToCart(cart);

        assertEquals(100.0, result.getUnitPrice());
        assertEquals(200.0, result.getTotalPrice());
        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    void testAddToCartInvalidUserId() {
        cart.setUserId(0);
        InputMismatchException ex = assertThrows(InputMismatchException.class,
                () -> cartService.addToCart(cart));
        assertTrue(ex.getMessage().contains("User ID must be between 1"));
    }

    @Test
    void testAddToCartInvalidProductId() {
        cart.setUserId(10);
        cart.setProductId(0);
        InputMismatchException ex = assertThrows(InputMismatchException.class,
                () -> cartService.addToCart(cart));
        assertTrue(ex.getMessage().contains("Product ID must be between 1"));
    }

    @Test
    void testAddToCartInvalidQuantity() {
        cart.setQuantity(0);
        InputMismatchException ex = assertThrows(InputMismatchException.class,
                () -> cartService.addToCart(cart));
        assertTrue(ex.getMessage().contains("Quantity must be a positive number"));
    }

    @Test
    void testAddToCartProductNotFound() {
        when(productRepository.findById(5)).thenReturn(null);

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> cartService.addToCart(cart));
        assertTrue(ex.getMessage().contains("Product with ID 5 does not exist"));
    }

    // ----------- deleteCartItem Tests -----------
    @Test
    void testDeleteCartItemSuccess() {
        when(cartRepository.deleteById(1)).thenReturn(1); // returns rows affected
        cartService.deleteCartItem(1);
        verify(cartRepository, times(1)).deleteById(1);
    }

    @Test
    void testDeleteCartItemInvalidId() {
        InputMismatchException ex = assertThrows(InputMismatchException.class,
                () -> cartService.deleteCartItem(0));
        assertTrue(ex.getMessage().contains("Cart ID must be between 1"));
    }

    // ----------- clearCartByUser Tests -----------
    @Test
    void testClearCartByUserSuccess() {
        when(cartRepository.clearByUserId(10)).thenReturn(2); // returns rows affected
        cartService.clearCartByUser(10);
        verify(cartRepository, times(1)).clearByUserId(10);
    }

    @Test
    void testClearCartByUserInvalidId() {
        InputMismatchException ex = assertThrows(InputMismatchException.class,
                () -> cartService.clearCartByUser(0));
        assertTrue(ex.getMessage().contains("User ID must be between 1"));
    }
}
