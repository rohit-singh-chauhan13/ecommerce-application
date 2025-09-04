package com.serviceflow.ecommerce.controller;

import com.serviceflow.ecommerce.model.Items;
import com.serviceflow.ecommerce.model.OrderPlaced;
import com.serviceflow.ecommerce.repository.OrderPlacedRepository;
import com.serviceflow.ecommerce.service.OrderPlacedService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderPlacedControllerTest {

    @Mock
    private OrderPlacedService orderPlacedService;
    
    @Mock
    private OrderPlacedRepository orderPlacedRepository;

    @InjectMocks
    private OrderPlacedController orderPlacedController;

    private OrderPlaced order;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Create mock Items list
        Items item1 = new Items();
        item1.setProductId(101);
        item1.setQuantity(2);

        Items item2 = new Items();
        item2.setProductId(102);
        item2.setQuantity(1);

        List<Items> items = Arrays.asList(item1, item2);

        order = new OrderPlaced();
        order.setOrderId("123");  // will be overwritten with UUID in checkout
        order.setUserId(1);
        order.setTotalAmount(100.0);
        order.setShippingAddress("Test Address");
        order.setItems(items);
    }

    // ----------- checkout tests -----------

    @Test
    void testCheckout_Success() {
        when(orderPlacedService.placeOrder(any(OrderPlaced.class))).thenReturn(order);

        Object response = orderPlacedController.checkout(1, order);

        assertTrue(response instanceof Map);
        Map<String, Object> resp = (Map<String, Object>) response;

        Map<String, Object> ordersMap = (Map<String, Object>) resp.get("Order Placed");
        List<?> ordersList = (List<?>) ordersMap.get("Orders");
        Map<?, ?> orderData = (Map<?, ?>) ordersList.get(0);

        assertTrue(orderData.containsKey("OrderId"));
        assertEquals(order.getTotalAmount(), orderData.get("TotalAmount"));
        assertEquals(order.getShippingAddress(), orderData.get("ShippingAddress"));

        // ✅ items come back as List<Items>
        List<?> itemsList = (List<?>) orderData.get("items");
        assertEquals(2, itemsList.size());

        Items firstItem = (Items) itemsList.get(0);
        assertEquals(101, firstItem.getProductId());
        assertEquals(2, firstItem.getQuantity());
    }


    @Test
    void testCheckout_Failure_ExceptionThrown() {
        when(orderPlacedService.placeOrder(any(OrderPlaced.class)))
                .thenThrow(new RuntimeException("DB error"));

        Object response = orderPlacedController.checkout(1, order);

        assertTrue(response instanceof Map);
        Map<?, ?> errorMap = (Map<?, ?>) response;
        assertEquals("DB error", errorMap.get("Error"));
    }

    // ----------- getOrdersByUser tests -----------

    @Test
    void testGetOrdersByUser_Success() {
        // given
        int userId = 101;

        OrderPlaced order1 = new OrderPlaced();
        order1.setOrderId("1");
        order1.setUserId(userId);
        order1.setStatus("Pending");

        OrderPlaced order2 = new OrderPlaced();
        order2.setOrderId("2");
        order2.setUserId(userId);
        order2.setStatus("Shipped");

        List<OrderPlaced> mockOrders = Arrays.asList(order1, order2);

        when(orderPlacedService.getOrdersByUser(userId)).thenReturn(mockOrders);

        // when
        Object response = orderPlacedController.getOrdersByUser(userId);

        // then
        assertTrue(response instanceof Map);
        Map<String, Object> resp = (Map<String, Object>) response;
        List<Map<String, Object>> result = (List<Map<String, Object>>) resp.get("Orders");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("1", result.get(0).get("OrderId"));
        assertEquals("2", result.get(1).get("OrderId"));

        verify(orderPlacedService, times(1)).getOrdersByUser(userId);
    }


    @Test
    void testGetOrdersByUser_EmptyList() {
        when(orderPlacedService.getOrdersByUser(1)).thenReturn(Collections.emptyList());

        Object response = orderPlacedController.getOrdersByUser(1);

        assertTrue(response instanceof Map);
        Map<String, Object> resp = (Map<String, Object>) response;
        assertTrue(((List<?>) resp.get("Orders")).isEmpty());
    }

    @Test
    void testGetOrdersByUser_ExceptionThrown() {
        when(orderPlacedService.getOrdersByUser(1)).thenThrow(new RuntimeException("DB failure"));

        Object response = orderPlacedController.getOrdersByUser(1);

        assertTrue(response instanceof Map);
        Map<?, ?> errorMap = (Map<?, ?>) response;
        assertEquals("DB failure", errorMap.get("Error"));
    }
}
