package com.serviceflow.ecommerce.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.serviceflow.ecommerce.model.Cart;
import com.serviceflow.ecommerce.service.CartService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.NoSuchElementException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(CartController.class)
public class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CartService cartService;

    private ObjectMapper objectMapper = new ObjectMapper();

    private Cart cart;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        cart.setId(1);
        cart.setUserId(10);
        cart.setProductId(5);
        cart.setQuantity(2);
    }

    @Test
    void testAddToCart_success() throws Exception {
        when(cartService.addToCart(any(Cart.class))).thenReturn(cart);

        mockMvc.perform(post("/cart")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(cart)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(cartService, times(1)).addToCart(any(Cart.class));
    }

    @Test
    void testAddToCart_invalidQuantity() throws Exception {
        cart.setQuantity(0);

        mockMvc.perform(post("/cart")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(cart)))
                .andExpect(status().isOk())
                .andExpect(content().string("Quantity must be greater than 0!"));
    }

    @Test
    void testGetCartItemsByUser_success() throws Exception {
        when(cartService.getCartItemsByUser(10)).thenReturn(Arrays.asList(cart));

        mockMvc.perform(get("/cart/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        verify(cartService, times(1)).getCartItemsByUser(10);
    }

    @Test
    void testGetCartItemsByUser_noItems() throws Exception {
        when(cartService.getCartItemsByUser(10)).thenThrow(new NoSuchElementException("No items in cart"));

        mockMvc.perform(get("/cart/10"))
                .andExpect(status().isOk())
                .andExpect(content().string("No items in cart"));
    }

    @Test
    void testDeleteCartItem_success() throws Exception {
        doNothing().when(cartService).deleteCartItem(1);

        mockMvc.perform(delete("/cart/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Cart item deleted successfully!")); // ✅ matches controller

        verify(cartService, times(1)).deleteCartItem(1);
    }

    @Test
    void testDeleteCartItem_invalidId() throws Exception {
        mockMvc.perform(delete("/cart/0"))
                .andExpect(status().isOk())
                .andExpect(content().string("Invalid cart ID! Please provide a positive number."));
    }

    @Test
    void testClearCart_success() throws Exception {
        doNothing().when(cartService).clearCartByUser(10);

        mockMvc.perform(delete("/cart/clear/10"))
                .andExpect(status().isOk())
                .andExpect(content().string("All cart items for user 10 deleted successfully!")); // ✅ matches controller

        verify(cartService, times(1)).clearCartByUser(10);
    }

    @Test
    void testClearCart_invalidUserId() throws Exception {
        mockMvc.perform(delete("/cart/clear/0"))
                .andExpect(status().isOk())
                .andExpect(content().string("Invalid user ID! Please provide a positive number."));
    }
}
