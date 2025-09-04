package com.serviceflow.ecommerce.controller;

import com.serviceflow.ecommerce.model.Cart;
import com.serviceflow.ecommerce.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/cart")
@CrossOrigin
public class CartController {

    @Autowired
    private CartService cartService;

    // Get cart items for a user
    @GetMapping("/{userId}")
    public Object getCart(@PathVariable int userId) {
        try {
            if (userId <= 0) {
                return "Invalid user ID! Please provide a positive number.";
            }
            List<Cart> cartItems = cartService.getCartItemsByUser(userId);
            return cartItems;
        } catch (NoSuchElementException e) {
            return e.getMessage(); // No items in cart
        } catch (Exception e) {
            return "Something went wrong while fetching the cart. Please try again!";
        }
    }

    // Add item to cart
    @PostMapping
    public Object addToCart(@RequestBody Cart cart) {
        try {
            if (cart.getUserId() <= 0) {
                return "Invalid user ID! Please provide a positive number.";
            }
            if (cart.getProductId() <= 0) {
                return "Invalid product ID! Please provide a positive number.";
            }
            if (cart.getQuantity() <= 0) {
                return "Quantity must be greater than 0!";
            }
            return cartService.addToCart(cart);
        } catch (NoSuchElementException e) {
            return e.getMessage(); // Product not found
        } catch (Exception e) {
            return "Something went wrong while adding the item to the cart. Please try again!";
        }
    }

    // Delete a single item by cart ID
    @DeleteMapping("/{cartId}")
    public String deleteCartItem(@PathVariable int cartId) {
        try {
            if (cartId <= 0) {
                return "Invalid cart ID! Please provide a positive number.";
            }
            cartService.deleteCartItem(cartId);
            return "Cart item deleted successfully!";
        } catch (Exception e) {
            return "Something went wrong while deleting the cart item. Please try again!";
        }
    }

    // Clear all items for a specific user
    @DeleteMapping("/clear/{userId}")
    public String clearCart(@PathVariable int userId) {
        try {
            if (userId <= 0) {
                return "Invalid user ID! Please provide a positive number.";
            }
            cartService.clearCartByUser(userId);
            return "All cart items for user " + userId + " deleted successfully!";
        } catch (Exception e) {
            return "Something went wrong while clearing the cart. Please try again!";
        }
    }
}
