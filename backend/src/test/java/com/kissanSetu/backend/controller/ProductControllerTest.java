
package com.kissanSetu.backend.controller;

import com.kissanSetu.backend.dto.ProductRequest;
import com.kissanSetu.backend.entity.Product;
import com.kissanSetu.backend.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductController productController;

    private Product createProduct() {

        Product product = new Product();

        product.setId(1L);
        product.setName("Rice");
        product.setCategory("Grains");
        product.setPrice(50.0);
        product.setUnit("kg");
        product.setImageUrl("rice.jpg");
        product.setFarmerName("Ramesh");
        product.setLocation("Hyderabad");
        product.setAvailableQuantity(20.0);
        product.setSold(false);

        return product;
    }

    private ProductRequest createRequest() {

        ProductRequest request = new ProductRequest();

        request.setName("Rice");
        request.setCategory("Grains");
        request.setPrice(50.0);
        request.setUnit("kg");
        request.setImageUrl("rice.jpg");
        request.setFarmerName("Ramesh");
        request.setLocation("Hyderabad");
        request.setAvailableQuantity(20.0);

        return request;
    }

    @Test
    void getAllProductsSuccessfully() {

        Product product = createProduct();

        when(productRepository.findAll())
                .thenReturn(List.of(product));

        ResponseEntity<List<com.kissanSetu.backend.dto.ProductResponse>>
                response = productController.getAllProducts();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());

        verify(productRepository).findAll();
    }

    @Test
    void getProductByIdSuccessfully() {

        Product product = createProduct();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ResponseEntity<?> response =
                productController.getProductById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(productRepository).findById(1L);
    }

    @Test
    void getProductByIdWhenProductDoesNotExist() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response =
                productController.getProductById(1L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void addProductSuccessfully() {

        ProductRequest request = createRequest();

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<?> response =
                productController.addProduct(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());

        ArgumentCaptor<Product> captor =
                ArgumentCaptor.forClass(Product.class);

        verify(productRepository).save(captor.capture());

        Product savedProduct = captor.getValue();

        assertNull(savedProduct.getId());
        assertEquals("Rice", savedProduct.getName());
        assertEquals("Grains", savedProduct.getCategory());
        assertEquals(50.0, savedProduct.getPrice());
        assertFalse(savedProduct.isSold());
    }

    @Test
    void updateProductSuccessfully() {

        Product product = createProduct();
        ProductRequest request = createRequest();

        request.setName("Basmati Rice");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<?> response =
                productController.updateProduct(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Basmati Rice", product.getName());

        verify(productRepository).findById(1L);
        verify(productRepository).save(product);
    }

    @Test
    void updateProductPutsRestockedProductBackOnSale() {
        Product product = new Product();
        product.setSold(true);
        ProductRequest request = new ProductRequest();
        request.setAvailableQuantity(5.0);
        request.setPrice(10.0);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        productController.updateProduct(1L, request);

        assertFalse(product.isSold());
    }

    @Test
    void updateProductWhenProductDoesNotExist() {

        ProductRequest request = createRequest();

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response =
                productController.updateProduct(1L, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void markProductAsSoldSuccessfully() {

        Product product = createProduct();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<?> response =
                productController.markProductAsSold(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(product.isSold());

        verify(productRepository).save(product);
    }

    @Test
    void markProductAsSoldWhenProductDoesNotExist() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response =
                productController.markProductAsSold(1L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void deleteProductSuccessfully() {

        when(productRepository.existsById(1L))
                .thenReturn(true);

        ResponseEntity<Void> response =
                productController.deleteProduct(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    void deleteProductWhenProductDoesNotExist() {

        when(productRepository.existsById(1L))
                .thenReturn(false);

        ResponseEntity<Void> response =
                productController.deleteProduct(1L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(productRepository, never()).deleteById(anyLong());
    }
}
