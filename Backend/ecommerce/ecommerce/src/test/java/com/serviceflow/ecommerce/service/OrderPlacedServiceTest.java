package com.serviceflow.ecommerce.service;

import com.serviceflow.ecommerce.model.Items;
import com.serviceflow.ecommerce.model.OrderPlaced;
import com.serviceflow.ecommerce.model.Product;
import com.serviceflow.ecommerce.repository.OrderPlacedRepository;
import com.serviceflow.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderPlacedServiceTest {

    @Mock
    private OrderPlacedRepository orderPlacedRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderPlacedService orderPlacedService;

    private Product product;
    private OrderPlaced order;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Product
        product = new Product();
        product.setProductId(1);
        product.setName("Laptop");
        product.setPrice(1000.0);
        product.setStockQuantity(10);

        // OrderPlaced with one item
        Items item = new Items();
        item.setProductId(1);
        item.setQuantity(2);

        order = new OrderPlaced();
        order.setUserId(1);
        order.setShippingAddress("Delhi");
        order.setItems(Collections.singletonList(item));
    }

    // ----------- getOrdersByUser Tests -----------

    @Test
    void testGetOrdersByUserSuccess() {
    	when(orderPlacedRepository.findByUserId(1)).thenReturn(Collections.singletonList(order));

        List<OrderPlaced> result = orderPlacedService.getOrdersByUser(1);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getUserId());
        verify(orderPlacedRepository, times(1)).findByUserId(1);
    }

    @Test
    void testGetOrdersByUserNoOrders() {
        when(orderPlacedRepository.findByUserId(1)).thenReturn(Collections.emptyList());

        List<OrderPlaced> result = orderPlacedService.getOrdersByUser(1);

        assertTrue(result.isEmpty());
        verify(orderPlacedRepository, times(1)).findByUserId(1);
    }

    // ----------- placeOrder Tests -----------

    @Test
    void testPlaceOrderSuccess() {
        when(productRepository.findById(1)).thenReturn(product);
        when(productRepository.update(product)).thenReturn(1);
        doNothing().when(orderPlacedRepository).save(any(OrderPlaced.class));

        OrderPlaced saved = orderPlacedService.placeOrder(order);

        assertNotNull(saved.getOrderDate());
        assertEquals("Pending", saved.getStatus());
        assertEquals(2000.0, saved.getTotalAmount()); // 2 * 1000
        assertEquals(8, product.getStockQuantity()); // 10 - 2

        verify(productRepository, times(1)).update(product);
        verify(orderPlacedRepository, times(1)).save(order);
    }

    @Test
    void testPlaceOrderProductNotFound() {
        when(productRepository.findById(1)).thenReturn(null);

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> orderPlacedService.placeOrder(order));

        assertTrue(ex.getMessage().contains("Product ID 1 not found"));
        verify(orderPlacedRepository, never()).save(any(OrderPlaced.class));
    }

    @Test
    void testPlaceOrderNotEnoughStock() {
        product.setStockQuantity(1);
        when(productRepository.findById(1)).thenReturn(product);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> orderPlacedService.placeOrder(order));

        assertTrue(ex.getMessage().contains("Not enough stock"));
        verify(orderPlacedRepository, never()).save(any(OrderPlaced.class));
    }

    @Test
    void testPlaceOrderExactlyAllStock() {
        product.setStockQuantity(2);
        when(productRepository.findById(1)).thenReturn(product);
        when(productRepository.update(product)).thenReturn(1);
        doNothing().when(orderPlacedRepository).save(any(OrderPlaced.class));

        OrderPlaced saved = orderPlacedService.placeOrder(order);

        assertEquals(0, product.getStockQuantity());
        assertEquals(2000.0, saved.getTotalAmount());
        assertEquals("Pending", saved.getStatus());

        verify(productRepository, times(1)).update(product);
        verify(orderPlacedRepository, times(1)).save(order);
    }
}
