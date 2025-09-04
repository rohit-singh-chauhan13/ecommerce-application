package com.serviceflow.ecommerce.service;

import com.serviceflow.ecommerce.model.Cart;
import com.serviceflow.ecommerce.model.Product;
import com.serviceflow.ecommerce.repository.CartRepository;
import com.serviceflow.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.InputMismatchException;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    // Get cart items by user
    public List<Cart> getCartItemsByUser(int userId) {
        if (userId <= 0 || userId > Integer.MAX_VALUE) {
            throw new InputMismatchException("User ID must be between 1 and " + Integer.MAX_VALUE);
        }
        List<Cart> cartItems = cartRepository.findByUserId(userId);
        if (cartItems == null || cartItems.isEmpty()) {
            throw new NoSuchElementException("No items found in the cart for user ID " + userId);
        }
        return cartItems;
    }

    // Add item to cart
    public Cart addToCart(Cart cart) {
        if (cart.getUserId() <= 0 || cart.getUserId() > Integer.MAX_VALUE) {
            throw new InputMismatchException("User ID must be between 1 and " + Integer.MAX_VALUE);
        }
        if (cart.getProductId() <= 0 || cart.getProductId() > Integer.MAX_VALUE) {
            throw new InputMismatchException("Product ID must be between 1 and " + Integer.MAX_VALUE);
        }
        if (cart.getQuantity() <= 0 || cart.getQuantity() > Integer.MAX_VALUE) {
            throw new InputMismatchException("Quantity must be a positive number and reasonable");
        }

        Product product = productRepository.findById(cart.getProductId());
        if (product == null) {
            throw new NoSuchElementException("Product with ID " + cart.getProductId() + " does not exist");
        }

        cart.setUnitPrice(product.getPrice());
        cart.setTotalPrice(product.getPrice() * cart.getQuantity());

        cartRepository.save(cart);
        return cart;
    }

    // Remove single item
    public void deleteCartItem(int cartId) {
        if (cartId <= 0 || cartId > Integer.MAX_VALUE) {
            throw new InputMismatchException("Cart ID must be between 1 and " + Integer.MAX_VALUE);
        }
        cartRepository.deleteById(cartId);
    }

    // Clear all items for a user
    public void clearCartByUser(int userId) {
        if (userId <= 0 || userId > Integer.MAX_VALUE) {
            throw new InputMismatchException("User ID must be between 1 and " + Integer.MAX_VALUE);
        }
        cartRepository.clearByUserId(userId);
    }
}
