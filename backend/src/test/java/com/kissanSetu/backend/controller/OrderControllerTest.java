
package com.kissanSetu.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.kissanSetu.backend.dto.CustomerOrderResponse;
import com.kissanSetu.backend.dto.OrderItemResponse;
import com.kissanSetu.backend.dto.OrderRequest;
import com.kissanSetu.backend.entity.CustomerOrder;
import com.kissanSetu.backend.entity.OrderItem;
import com.kissanSetu.backend.service.OrderService;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private OrderRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new OrderRequest();

        OrderRequest.CustomerReference customer =
                new OrderRequest.CustomerReference();
        customer.setId(1L);

        validRequest.setCustomer(customer);
        validRequest.setDeliveryAddress("Hyderabad");

        OrderRequest.OrderItemRequest item =
                new OrderRequest.OrderItemRequest();

        validRequest.setItems(List.of(item));
    }

    // PLACE ORDER TESTS

    @Test
    void testPlaceOrderSuccess() {
        CustomerOrder order = new CustomerOrder();

        when(orderService.placeOrder(
                eq(1L), anyList(), eq("Hyderabad")))
                .thenReturn(order);

        ResponseEntity<?> response =
                orderController.placeOrder(validRequest);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(orderService).placeOrder(
                eq(1L), anyList(), eq("Hyderabad"));
    }

    @Test
    void testPlaceOrderWithoutCustomer() {
        validRequest.setCustomer(null);

        ResponseEntity<?> response =
                orderController.placeOrder(validRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(orderService);
    }

    @Test
    void testPlaceOrderWithoutCustomerId() {
        OrderRequest.CustomerReference customer =
                new OrderRequest.CustomerReference();

        customer.setId(null);
        validRequest.setCustomer(customer);

        ResponseEntity<?> response =
                orderController.placeOrder(validRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(orderService);
    }

    @Test
    void testPlaceOrderWithoutItems() {
        validRequest.setItems(null);

        ResponseEntity<?> response =
                orderController.placeOrder(validRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(orderService);
    }

    @Test
    void testPlaceOrderWithEmptyItems() {
        validRequest.setItems(List.of());

        ResponseEntity<?> response =
                orderController.placeOrder(validRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(orderService);
    }

    @Test
    void testPlaceOrderWithoutDeliveryAddress() {
        validRequest.setDeliveryAddress(null);

        ResponseEntity<?> response =
                orderController.placeOrder(validRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(orderService);
    }

    @Test
    void testPlaceOrderWithBlankDeliveryAddress() {
        validRequest.setDeliveryAddress("   ");

        ResponseEntity<?> response =
                orderController.placeOrder(validRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(orderService);
    }

    @Test
    void testPlaceOrderWithServiceException() {
        when(orderService.placeOrder(
                eq(1L), anyList(), eq("Hyderabad")))
                .thenThrow(new IllegalArgumentException("Invalid order"));

        ResponseEntity<?> response =
                orderController.placeOrder(validRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // CUSTOMER ORDERS TESTS

    @Test
    void testGetCustomerOrders() {
        CustomerOrder order = new CustomerOrder();

        when(orderService.getCustomerOrders(1L))
                .thenReturn(List.of(order));

        ResponseEntity<List<CustomerOrderResponse>> response =
                orderController.getCustomerOrders(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void testGetCustomerOrdersEmpty() {
        when(orderService.getCustomerOrders(1L))
                .thenReturn(List.of());

        ResponseEntity<List<CustomerOrderResponse>> response =
                orderController.getCustomerOrders(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().size());
    }

    // FARMER ORDERS TESTS

    @Test
    void testGetFarmerOrders() {
        OrderItem item = new OrderItem();

        when(orderService.getFarmerOrders("Farmer"))
                .thenReturn(List.of(item));

        ResponseEntity<List<OrderItemResponse>> response =
                orderController.getFarmerOrders("Farmer");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void testGetFarmerOrdersEmpty() {
        when(orderService.getFarmerOrders("Farmer"))
                .thenReturn(List.of());

        ResponseEntity<List<OrderItemResponse>> response =
                orderController.getFarmerOrders("Farmer");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().size());
    }

    // UPDATE FARMER ORDER STATUS TESTS

    @Test
    void testUpdateFarmerOrderStatusSuccess() {
        doNothing().when(orderService)
                .updateFarmerOrderStatus(1L, "Farmer", "SHIPPED");

        ResponseEntity<?> response =
                orderController.updateFarmerOrderStatus(
                        1L,
                        Map.of(
                                "farmerName", "Farmer",
                                "status", "SHIPPED"));

        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(orderService).updateFarmerOrderStatus(
                1L, "Farmer", "SHIPPED");
    }

    @Test
    void testUpdateFarmerOrderStatusWithoutFarmerName() {
        ResponseEntity<?> response =
                orderController.updateFarmerOrderStatus(
                        1L,
                        Map.of("status", "SHIPPED"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(orderService);
    }

    @Test
    void testUpdateFarmerOrderStatusWithBlankFarmerName() {
        ResponseEntity<?> response =
                orderController.updateFarmerOrderStatus(
                        1L,
                        Map.of(
                                "farmerName", " ",
                                "status", "SHIPPED"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(orderService);
    }

    @Test
    void testUpdateFarmerOrderStatusWithoutStatus() {
        ResponseEntity<?> response =
                orderController.updateFarmerOrderStatus(
                        1L,
                        Map.of("farmerName", "Farmer"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(orderService);
    }

    @Test
    void testUpdateFarmerOrderStatusWithBlankStatus() {
        ResponseEntity<?> response =
                orderController.updateFarmerOrderStatus(
                        1L,
                        Map.of(
                                "farmerName", "Farmer",
                                "status", " "));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(orderService);
    }

    @Test
    void testUpdateFarmerOrderStatusWithServiceException() {
        doThrow(new IllegalArgumentException("Invalid status"))
                .when(orderService)
                .updateFarmerOrderStatus(1L, "Farmer", "SHIPPED");

        ResponseEntity<?> response =
                orderController.updateFarmerOrderStatus(
                        1L,
                        Map.of(
                                "farmerName", "Farmer",
                                "status", "SHIPPED"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
