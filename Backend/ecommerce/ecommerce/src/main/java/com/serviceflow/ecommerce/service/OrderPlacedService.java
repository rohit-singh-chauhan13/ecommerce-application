package com.serviceflow.ecommerce.service;

import com.serviceflow.ecommerce.model.Items;
import com.serviceflow.ecommerce.model.OrderPlaced;
import com.serviceflow.ecommerce.model.Product;
import com.serviceflow.ecommerce.repository.OrderPlacedRepository;
import com.serviceflow.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrderPlacedService {

    @Autowired
    private OrderPlacedRepository orderPlacedRepository;

    @Autowired
    private ProductRepository productRepository;

    // Accept OrderPlaced object directly
    public OrderPlaced placeOrder(OrderPlaced order) {
//        int userId = order.getUserId();
        List<Items> items = order.getItems();

        if (items == null || items.isEmpty())
            throw new NoSuchElementException("Order must contain at least one item");

        double totalOrderAmount = 0.0;
        Timestamp orderDate = new Timestamp(System.currentTimeMillis());
        order.setOrderDate(orderDate);
        order.setStatus("Pending"); // backend generates status

        // Process items: calculate total and deduct stock
        for (Items item : items) {
            Product product = productRepository.findById(item.getProductId());
            if (product == null)
                throw new NoSuchElementException("Product ID " + item.getProductId() + " not found");

            if (item.getQuantity() <= 0)
                throw new IllegalArgumentException("Quantity must be > 0");

            if (product.getStockQuantity() < item.getQuantity())
                throw new IllegalArgumentException("Not enough stock for product " + product.getProductId());

            // Set unitPrice and totalPrice
            item.setUnitPrice(product.getPrice());
            item.setTotalPrice(product.getPrice() * item.getQuantity());

            totalOrderAmount += item.getTotalPrice();

            // Deduct stock
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.update(product);
        }

        order.setTotalAmount(totalOrderAmount);

        // Save order along with items
        orderPlacedRepository.save(order);
        return order;
    }

    public List<OrderPlaced> getOrdersByUser(int userId) {
        return orderPlacedRepository.findByUserId(userId);
    }
}
