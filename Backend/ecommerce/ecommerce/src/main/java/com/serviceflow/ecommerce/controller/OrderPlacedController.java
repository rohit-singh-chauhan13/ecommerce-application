package com.serviceflow.ecommerce.controller;

import com.serviceflow.ecommerce.model.OrderPlaced;
import com.serviceflow.ecommerce.service.OrderPlacedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
@CrossOrigin
public class OrderPlacedController {

    @Autowired
    private OrderPlacedService orderPlacedService;

    @PostMapping("/checkout")
    public Object checkout(@RequestHeader("userId") int userId, @RequestBody OrderPlaced order) {
        try {
            order.setUserId(userId);
            order.setOrderId(UUID.randomUUID().toString());
            orderPlacedService.placeOrder(order);

            Map<String, Object> orderData = new HashMap<>();
            orderData.put("OrderId", order.getOrderId());
            orderData.put("items", order.getItems());
            orderData.put("ShippingAddress", order.getShippingAddress());
            orderData.put("TotalAmount", order.getTotalAmount());

            // Java 8 compatible: use HashMap and Arrays.asList
            Map<String, Object> ordersMap = new HashMap<>();
            ordersMap.put("Orders", Arrays.asList(orderData));

            Map<String, Object> response = new HashMap<>();
            response.put("Order Placed", ordersMap);

            return response;

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return error;
        }
    }

    @GetMapping("/user/{userId}")
    public Object getOrdersByUser(@PathVariable int userId) {
        try {
            List<OrderPlaced> orders = orderPlacedService.getOrdersByUser(userId);
            List<Map<String, Object>> ordersList = new ArrayList<>();

            for (OrderPlaced order : orders) {
                Map<String, Object> orderData = new HashMap<>();
                orderData.put("OrderId", order.getOrderId());
                orderData.put("items", order.getItems());
                orderData.put("ShippingAddress", order.getShippingAddress());
                orderData.put("TotalAmount", order.getTotalAmount());
                ordersList.add(orderData);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("Orders", ordersList);
            return response;

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return error;
        }
    }

}
