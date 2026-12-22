
package com.kissanSetu.backend.service;

import com.kissanSetu.backend.dto.OrderRequest;
import com.kissanSetu.backend.entity.Customer;
import com.kissanSetu.backend.entity.CustomerOrder;
import com.kissanSetu.backend.entity.OrderItem;
import com.kissanSetu.backend.entity.Product;
import com.kissanSetu.backend.repository.CustomerOrderRepository;
import com.kissanSetu.backend.repository.CustomerRepository;
import com.kissanSetu.backend.repository.OrderItemRepository;
import com.kissanSetu.backend.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private CustomerOrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @InjectMocks
    private OrderService orderService;

    private OrderRequest.OrderItemRequest createRequest(
            Long productId, int quantity) {

        OrderRequest.ProductReference productReference =
                new OrderRequest.ProductReference();

        productReference.setId(productId);

        OrderRequest.OrderItemRequest itemRequest =
                new OrderRequest.OrderItemRequest();

        itemRequest.setProduct(productReference);
        itemRequest.setQuantity(quantity);

        return itemRequest;
    }

    private Product createProduct() {

        Product product = new Product();

        product.setId(1L);
        product.setName("Rice");
        product.setPrice(50.0);
        product.setAvailableQuantity(20);
        product.setFarmerName("Ramesh");
        product.setSold(false);

        return product;
    }

    @Test
    void placeOrderSuccessfully() {

        Customer customer = mock(Customer.class);
        Product product = createProduct();

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerOrder result = orderService.placeOrder(
                1L,
                List.of(createRequest(1L, 2)),
                " Hyderabad "
        );

        assertNotNull(result);
        assertEquals(100.0, result.getTotalAmount());
        assertEquals("Hyderabad", result.getDeliveryAddress());
        assertEquals("PLACED", result.getStatus());
        assertEquals(1, result.getItems().size());
        assertEquals(18.0, product.getAvailableQuantity());

        verify(productRepository).save(product);
        verify(orderRepository).save(any(CustomerOrder.class));
    }

    @Test
    void placeOrderWithNullCustomerId() {

        List<OrderRequest.OrderItemRequest> items =
                List.of(createRequest(1L, 1));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        null, items, "Hyderabad"
                )
        );
    }

    @Test
    void placeOrderWithEmptyItems() {

        List<OrderRequest.OrderItemRequest> items = List.of();

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        1L, items, "Hyderabad"
                )
        );
    }

    @Test
    void placeOrderWithNullItems() {

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        1L, null, "Hyderabad"
                )
        );
    }

    @Test
    void placeOrderWithBlankAddress() {

        List<OrderRequest.OrderItemRequest> items =
                List.of(createRequest(1L, 1));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        1L, items, " "
                )
        );
    }

    @Test
    void placeOrderWhenCustomerDoesNotExist() {

        List<OrderRequest.OrderItemRequest> items =
                List.of(createRequest(1L, 1));

        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        1L, items, "Hyderabad"
                )
        );
    }

    @Test
    void placeOrderWithInvalidQuantity() {

        Customer customer = mock(Customer.class);

        List<OrderRequest.OrderItemRequest> items =
                List.of(createRequest(1L, 0));

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        1L, items, "Hyderabad"
                )
        );
    }

    @Test
    void placeOrderWhenProductDoesNotExist() {

        Customer customer = mock(Customer.class);

        List<OrderRequest.OrderItemRequest> items =
                List.of(createRequest(1L, 1));

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        1L, items, "Hyderabad"
                )
        );
    }

    @Test
    void placeOrderWithInsufficientStock() {

        Customer customer = mock(Customer.class);
        Product product = createProduct();

        List<OrderRequest.OrderItemRequest> items =
                List.of(createRequest(1L, 5));

        product.setAvailableQuantity(1);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        1L, items, "Hyderabad"
                )
        );
    }

    @Test
    void placeOrderWhenProductIsSold() {

        Customer customer = mock(Customer.class);
        Product product = createProduct();

        List<OrderRequest.OrderItemRequest> items =
                List.of(createRequest(1L, 1));

        product.setSold(true);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        1L, items, "Hyderabad"
                )
        );
    }

    @Test
    void placeOrderWithInvalidProductPrice() {

        Customer customer = mock(Customer.class);
        Product product = createProduct();

        List<OrderRequest.OrderItemRequest> items =
                List.of(createRequest(1L, 1));

        product.setPrice(0.0);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        1L, items, "Hyderabad"
                )
        );
    }

    @Test
    void getCustomerOrdersSuccessfully() {

        when(customerRepository.existsById(1L))
                .thenReturn(true);

        List<CustomerOrder> orders = List.of(new CustomerOrder());

        when(orderRepository.findByCustomerIdOrderByOrderDateDesc(1L))
                .thenReturn(orders);

        List<CustomerOrder> result =
                orderService.getCustomerOrders(1L);

        assertEquals(1, result.size());

        verify(orderRepository)
                .findByCustomerIdOrderByOrderDateDesc(1L);
    }

    @Test
    void getCustomerOrdersWithNullId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.getCustomerOrders(null)
        );
    }

    @Test
    void getCustomerOrdersWhenCustomerDoesNotExist() {

        when(customerRepository.existsById(1L))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.getCustomerOrders(1L)
        );
    }

    @Test
    void getFarmerOrdersSuccessfully() {

        List<OrderItem> items = List.of(new OrderItem());

        when(orderItemRepository
                .findByProductFarmerNameIgnoreCase("Ramesh"))
                .thenReturn(items);

        List<OrderItem> result =
                orderService.getFarmerOrders(" Ramesh ");

        assertEquals(1, result.size());
    }

    @Test
    void getFarmerOrdersWithBlankName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.getFarmerOrders(" ")
        );
    }

    @Test
    void updateFarmerOrderStatusWithNullId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateFarmerOrderStatus(
                        null, "Ramesh", "ACCEPTED"
                )
        );
    }

    @Test
    void updateFarmerOrderStatusWithInvalidStatus() {

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateFarmerOrderStatus(
                        1L, "Ramesh", "PENDING"
                )
        );
    }

    @Test
    void updateFarmerOrderStatusWhenItemDoesNotExist() {

        when(orderItemRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateFarmerOrderStatus(
                        1L, "Ramesh", "ACCEPTED"
                )
        );
    }

    @Test
    void updateFarmerOrderStatusWithWrongFarmer() {

        Product product = createProduct();

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setStatus("PLACED");

        when(orderItemRepository.findById(1L))
                .thenReturn(Optional.of(item));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateFarmerOrderStatus(
                        1L, "Another Farmer", "ACCEPTED"
                )
        );
    }

    @Test
    void acceptFarmerOrderSuccessfully() {

        Product product = createProduct();

        CustomerOrder parentOrder = new CustomerOrder();

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);
        item.setStatus("PLACED");
        item.setCustomerOrder(parentOrder);

        parentOrder.setItems(List.of(item));

        when(orderItemRepository.findById(1L))
                .thenReturn(Optional.of(item));

        orderService.updateFarmerOrderStatus(
                1L, "Ramesh", "ACCEPTED"
        );

        assertEquals("ACCEPTED", item.getStatus());
        assertEquals("ACCEPTED", parentOrder.getStatus());

        verify(orderItemRepository).save(item);
        verify(orderRepository).save(parentOrder);
    }

    @Test
    void rejectFarmerOrderAndRestoreStock() {

        Product product = createProduct();
        product.setAvailableQuantity(15);

        CustomerOrder parentOrder = new CustomerOrder();

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(5);
        item.setStatus("PLACED");
        item.setCustomerOrder(parentOrder);

        parentOrder.setItems(List.of(item));

        when(orderItemRepository.findById(1L))
                .thenReturn(Optional.of(item));

        orderService.updateFarmerOrderStatus(
                1L, "Ramesh", "REJECTED"
        );

        assertEquals("REJECTED", item.getStatus());
        assertEquals("REJECTED", parentOrder.getStatus());
        assertEquals(20.0, product.getAvailableQuantity());
        assertFalse(product.isSold());

        verify(productRepository).save(product);
        verify(orderItemRepository).save(item);
        verify(orderRepository).save(parentOrder);
    }

    @Test
    void updateOrderStatusToPartiallyProcessed() {

        Product product = createProduct();

        CustomerOrder parentOrder = new CustomerOrder();

        OrderItem firstItem = new OrderItem();
        firstItem.setProduct(product);
        firstItem.setQuantity(1);
        firstItem.setStatus("PLACED");
        firstItem.setCustomerOrder(parentOrder);

        OrderItem secondItem = new OrderItem();
        secondItem.setProduct(product);
        secondItem.setQuantity(1);
        secondItem.setStatus("PLACED");
        secondItem.setCustomerOrder(parentOrder);

        parentOrder.setItems(Arrays.asList(firstItem, secondItem));

        when(orderItemRepository.findById(1L))
                .thenReturn(Optional.of(firstItem));

        orderService.updateFarmerOrderStatus(
                1L, "Ramesh", "ACCEPTED"
        );

        assertEquals("ACCEPTED", firstItem.getStatus());
        assertEquals("PARTIALLY_PROCESSED", parentOrder.getStatus());
    }

    @Test
    void updateAlreadyProcessedOrder() {

        Product product = createProduct();

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setStatus("ACCEPTED");

        when(orderItemRepository.findById(1L))
                .thenReturn(Optional.of(item));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateFarmerOrderStatus(
                        1L, "Ramesh", "REJECTED"
                )
        );
    }
}
