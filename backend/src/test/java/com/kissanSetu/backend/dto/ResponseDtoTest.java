
package com.kissanSetu.backend.dto;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.kissanSetu.backend.entity.Customer;
import com.kissanSetu.backend.entity.CustomerOrder;
import com.kissanSetu.backend.entity.OrderItem;
import com.kissanSetu.backend.entity.Product;

class ResponseDtoTest {

    private void testGetters(Object object) {
        assertNotNull(object);

        for (Method method : object.getClass().getMethods()) {
            if ((method.getName().startsWith("get")
                    || method.getName().startsWith("is"))
                    && method.getParameterCount() == 0
                    && !method.getName().equals("getClass")) {

                assertDoesNotThrow(() -> method.invoke(object));
            }
        }
    }

    @Test
    void testLoginResponse() {
        LoginResponse response = new LoginResponse(
                "Login successful", 1L, "Test User",
                "test@gmail.com", "Hyderabad", null, null
        );

        testGetters(response);
    }

    @Test
    void testLoginResponseWithNullValues() {
        LoginResponse response = new LoginResponse(
                "Success", null, null, null, null, null, null
        );

        testGetters(response);
    }

    @Test
    void testProductResponse() {
        Product product = createProduct();

        ProductResponse response = new ProductResponse(product);

        testGetters(response);
    }

    @Test
    void testCustomerOrderResponse() {
        CustomerOrder order = new CustomerOrder();

        CustomerOrderResponse response = new CustomerOrderResponse(order);

        testGetters(response);
    }

    @Test
    void testCustomerOrderResponseWithCustomerAndItems() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setFullName("Test Customer");
        customer.setEmail("customer@gmail.com");

        OrderItem item = new OrderItem();
        item.setId(10L);
        item.setProduct(createProduct());
        item.setQuantity(5);
        item.setPrice(250.0);
        item.setStatus("PLACED");

        CustomerOrder order = new CustomerOrder();
        order.setId(100L);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(250.0);
        order.setDeliveryAddress("Hyderabad");
        order.setStatus("PLACED");
        order.setCustomer(customer);
        order.setItems(List.of(item));

        CustomerOrderResponse response =
                new CustomerOrderResponse(order);

        testGetters(response);
        testGetters(response.getCustomer());

        assertNotNull(response.getItems());
        testGetters(response.getItems().get(0));
        testGetters(response.getItems().get(0).getProduct());
    }

    @Test
    void testCustomerOrderResponseWithoutCustomer() {
        CustomerOrder order = new CustomerOrder();

        order.setCustomer(null);
        order.setOrderDate(null);
        order.setItems(List.of());

        CustomerOrderResponse response =
                new CustomerOrderResponse(order);

        testGetters(response);
    }

    @Test
    void testOrderItemResponseWithNullValues() {
        OrderItem item = new OrderItem();

        item.setProduct(null);
        item.setCustomerOrder(null);
        item.setQuantity(2);
        item.setPrice(100.0);

        OrderItemResponse response = new OrderItemResponse(item);

        testGetters(response);
    }

    @Test
    void testOrderItemResponseWithProduct() {
        OrderItem item = new OrderItem();
        item.setProduct(createProduct());
        item.setQuantity(2);
        item.setPrice(80.0);

        OrderItemResponse response = new OrderItemResponse(item);

        testGetters(response);
    }

    @Test
    void testOrderRequest() {
        OrderRequest request = new OrderRequest();

        OrderRequest.CustomerReference customer =
                new OrderRequest.CustomerReference();
        customer.setId(1L);

        OrderRequest.ProductReference product =
                new OrderRequest.ProductReference();
        product.setId(10L);

        OrderRequest.OrderItemRequest item =
                new OrderRequest.OrderItemRequest();
        item.setProduct(product);
        item.setQuantity(5);

        request.setCustomer(customer);
        request.setDeliveryAddress("Hyderabad");
        request.setItems(List.of(item));

        testGetters(request);
        testGetters(customer);
        testGetters(item);
        testGetters(product);
    }

    @Test
    void testOrderRequestWithNullValues() {
        OrderRequest request = new OrderRequest();

        request.setCustomer(null);
        request.setDeliveryAddress(null);
        request.setItems(null);

        testGetters(request);

        OrderRequest.CustomerReference customer =
                new OrderRequest.CustomerReference();
        customer.setId(null);

        testGetters(customer);
    }

    @Test
    void testOrderItemRequestWithNullValues() {
        OrderRequest.OrderItemRequest item =
                new OrderRequest.OrderItemRequest();

        item.setProduct(null);
        item.setQuantity(0);

        testGetters(item);
    }

    @Test
    void testProductReferenceWithNullId() {
        OrderRequest.ProductReference product =
                new OrderRequest.ProductReference();

        product.setId(null);

        testGetters(product);
    }

    private Product createProduct() {
        Product product = new Product();

        product.setId(1L);
        product.setName("Rice");
        product.setCategory("Grains");
        product.setPrice(50.0);
        product.setUnit("KG");
        product.setImageUrl("rice.jpg");
        product.setFarmerName("Test Farmer");
        product.setLocation("Hyderabad");
        product.setAvailableQuantity(100.0);
        product.setSold(false);

        return product;
    }
}
