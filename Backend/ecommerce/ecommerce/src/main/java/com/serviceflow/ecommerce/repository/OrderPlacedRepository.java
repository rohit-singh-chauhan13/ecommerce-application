package com.serviceflow.ecommerce.repository;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.serviceflow.ecommerce.model.Items;
import com.serviceflow.ecommerce.model.OrderPlaced;

@Repository
public class OrderPlacedRepository {

	private final JdbcTemplate jdbcTemplate;

	@Autowired
	public OrderPlacedRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	// Save an order with multiple items
	public void save(OrderPlaced order) {
		String sql = "INSERT INTO order_placed (user_id, items, total_amount, status, order_date, shipping_address) VALUES (?, ?, ?, ?, ?, ?)";

		Timestamp orderDate = new Timestamp(System.currentTimeMillis());
		if (order.getStatus() == null)
			order.setStatus("Pending");

		// Convert items to JSON string
		ObjectMapper mapper = new ObjectMapper();
		String itemsJson = "";
		try {
			itemsJson = mapper.writeValueAsString(order.getItems());
		} catch (JsonProcessingException e) {
			throw new RuntimeException("Failed to convert items to JSON", e);
		}

		jdbcTemplate.update(sql, order.getUserId(), itemsJson, order.getTotalAmount(), order.getStatus(), orderDate,
				order.getShippingAddress());

		order.setOrderDate(orderDate);
	}

	// Fetch orders for a user
	// Fetch orders for a user
	@SuppressWarnings("deprecation")
	public List<OrderPlaced> findByUserId(int userId) {
		String orderSql = "SELECT * FROM order_placed WHERE user_id = ? ORDER BY order_date DESC";
		return jdbcTemplate.query(orderSql, new Object[] { userId }, (rs, rowNum) -> {
			OrderPlaced order = new OrderPlaced();
			order.setOrderId(rs.getString("order_id"));
			order.setUserId(rs.getInt("user_id"));
			order.setTotalAmount(rs.getDouble("total_amount"));
			order.setStatus(rs.getString("status"));
			order.setOrderDate(rs.getTimestamp("order_date"));
			order.setShippingAddress(rs.getString("shipping_address"));

			// Parse items JSON
			String itemsJson = rs.getString("items");
			ObjectMapper mapper = new ObjectMapper();
			List<Items> items = new ArrayList<>();
			if (itemsJson != null && !itemsJson.isEmpty()) {
				try {
					items = Arrays.asList(mapper.readValue(itemsJson, Items[].class));
				} catch (JsonProcessingException e) {
					throw new RuntimeException("Failed to parse items JSON", e);
				}
			}
			order.setItems(items);
			return order;
		});
	}

	// Fetch all orders
	public List<OrderPlaced> findAll() {
		String orderSql = "SELECT * FROM order_placed ORDER BY order_date DESC";
		return jdbcTemplate.query(orderSql, (rs, rowNum) -> {
			OrderPlaced order = new OrderPlaced();
			order.setOrderId(rs.getString("order_id"));
			order.setUserId(rs.getInt("user_id"));
			order.setTotalAmount(rs.getDouble("total_amount"));
			order.setStatus(rs.getString("status"));
			order.setOrderDate(rs.getTimestamp("order_date"));
			order.setShippingAddress(rs.getString("shipping_address"));

			// Parse items JSON
			String itemsJson = rs.getString("items");
			ObjectMapper mapper = new ObjectMapper();
			List<Items> items = new ArrayList<>();
			if (itemsJson != null && !itemsJson.isEmpty()) {
				try {
					items = Arrays.asList(mapper.readValue(itemsJson, Items[].class));
				} catch (JsonProcessingException e) {
					throw new RuntimeException("Failed to parse items JSON", e);
				}
			}
			order.setItems(items);
			return order;
		});
	}

}
