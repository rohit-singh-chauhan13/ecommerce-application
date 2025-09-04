package com.serviceflow.ecommerce.repository;

import com.serviceflow.ecommerce.model.Cart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CartRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Get all cart items by user
    public List<Cart> findByUserId(int userId) {
        String sql = "SELECT * FROM cart WHERE user_id = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Cart.class), userId);
    }

    // Add item to cart
    public int save(Cart cart) {
        String sql = "INSERT INTO cart (user_id, product_id, quantity, unit_price, total_price) VALUES (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                cart.getUserId(),
                cart.getProductId(),
                cart.getQuantity(),
                cart.getUnitPrice(),
                cart.getTotalPrice());
    }


    // Delete single cart item
    public int deleteById(int id) {
        String sql = "DELETE FROM cart WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    // Clear cart by user
    public int clearByUserId(int userId) {
        String sql = "DELETE FROM cart WHERE user_id = ?";
        return jdbcTemplate.update(sql, userId);
    }
}
