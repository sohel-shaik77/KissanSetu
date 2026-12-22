
package com.kissanSetu.backend.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.kissanSetu.backend.dto.CustomerRegistrationRequest;
import com.kissanSetu.backend.dto.LoginRequest;
import com.kissanSetu.backend.dto.LoginResponse;
import com.kissanSetu.backend.dto.SellerRegistrationRequest;
import com.kissanSetu.backend.entity.Customer;
import com.kissanSetu.backend.entity.Seller;
import com.kissanSetu.backend.repository.CustomerRepository;
import com.kissanSetu.backend.repository.SellerRepository;

@ExtendWith(MockitoExtension.class)
class RegistrationControllerTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private SellerRepository sellerRepository;

    @InjectMocks
    private RegistrationController registrationController;

    private CustomerRegistrationRequest customerRequest;
    private SellerRegistrationRequest sellerRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        customerRequest = new CustomerRegistrationRequest();
        customerRequest.setFullName("  Rahul Kumar  ");
        customerRequest.setEmail(" rahul@gmail.com ");
        customerRequest.setPhone("9876543210");
        customerRequest.setDeliveryLocation("Hyderabad");
        customerRequest.setPassword("password123");

        sellerRequest = new SellerRegistrationRequest();
        sellerRequest.setFullName("  Ramesh Farmer  ");
        sellerRequest.setEmail(" ramesh@gmail.com ");
        sellerRequest.setPhone("9876543210");
        sellerRequest.setFarmName("Green Farm");
        sellerRequest.setFarmLocation("Nalgonda");
        sellerRequest.setPassword("password123");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("rahul@gmail.com");
        loginRequest.setPassword("password123");
    }

    @Test
    void registerCustomerSuccessfully() {
        when(customerRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(false);
        when(sellerRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(false);

        ResponseEntity<?> response =
                registrationController.registerCustomer(customerRequest);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(
                "Customer registered successfully.",
                response.getBody().toString().contains(
                        "Customer registered successfully.")
                        ? "Customer registered successfully." : "");

        ArgumentCaptor<Customer> captor =
                ArgumentCaptor.forClass(Customer.class);

        verify(customerRepository).save(captor.capture());

        Customer saved = captor.getValue();
        assertEquals("Rahul Kumar", saved.getFullName());
        assertEquals("rahul@gmail.com", saved.getEmail());
        assertEquals("Hyderabad", saved.getDeliveryLocation());
        assertNotNull(saved.getPassword());
        assertNotEquals("password123", saved.getPassword());
    }

    @Test
    void registerCustomerWhenEmailAlreadyExists() {
        when(customerRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(true);

        ResponseEntity<?> response =
                registrationController.registerCustomer(customerRequest);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void registerCustomerWhenEmailExistsForSeller() {
        when(customerRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(false);
        when(sellerRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(true);

        ResponseEntity<?> response =
                registrationController.registerCustomer(customerRequest);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void registerSellerSuccessfully() {
        when(sellerRepository.existsByEmailIgnoreCase("ramesh@gmail.com"))
                .thenReturn(false);
        when(customerRepository.existsByEmailIgnoreCase("ramesh@gmail.com"))
                .thenReturn(false);

        ResponseEntity<?> response =
                registrationController.registerSeller(sellerRequest);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        ArgumentCaptor<Seller> captor =
                ArgumentCaptor.forClass(Seller.class);

        verify(sellerRepository).save(captor.capture());

        Seller saved = captor.getValue();
        assertEquals("Ramesh Farmer", saved.getFullName());
        assertEquals("ramesh@gmail.com", saved.getEmail());
        assertEquals("Green Farm", saved.getFarmName());
        assertEquals("Nalgonda", saved.getFarmLocation());
        assertNotEquals("password123", saved.getPassword());
    }

    @Test
    void registerSellerWhenEmailAlreadyExists() {
        when(sellerRepository.existsByEmailIgnoreCase("ramesh@gmail.com"))
                .thenReturn(true);

        ResponseEntity<?> response =
                registrationController.registerSeller(sellerRequest);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        verify(sellerRepository, never()).save(any(Seller.class));
    }

    @Test
    void registerSellerWhenEmailExistsForCustomer() {
        when(sellerRepository.existsByEmailIgnoreCase("ramesh@gmail.com"))
                .thenReturn(false);
        when(customerRepository.existsByEmailIgnoreCase("ramesh@gmail.com"))
                .thenReturn(true);

        ResponseEntity<?> response =
                registrationController.registerSeller(sellerRequest);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        verify(sellerRepository, never()).save(any(Seller.class));
    }

    @Test
    void loginCustomerSuccessfully() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setFullName("Rahul Kumar");
        customer.setEmail("rahul@gmail.com");
        customer.setDeliveryLocation("Hyderabad");
        customer.setPassword(
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                        .encode("password123"));

        when(customerRepository.findByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(Optional.of(customer));

        ResponseEntity<Object> response =
                registrationController.loginCustomer(loginRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertInstanceOf(LoginResponse.class, response.getBody());
    }

    @Test
    void loginCustomerWhenEmailDoesNotExist() {
        when(customerRepository.findByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(Optional.empty());

        ResponseEntity<Object> response =
                registrationController.loginCustomer(loginRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void loginCustomerWithWrongPassword() {
        Customer customer = new Customer();
        customer.setPassword(
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                        .encode("differentPassword"));

        when(customerRepository.findByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(Optional.of(customer));

        ResponseEntity<Object> response =
                registrationController.loginCustomer(loginRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void loginSellerSuccessfully() {
        Seller seller = new Seller();
        seller.setId(2L);
        seller.setFullName("Ramesh Farmer");
        seller.setEmail("ramesh@gmail.com");
        seller.setFarmName("Green Farm");
        seller.setFarmLocation("Nalgonda");
        seller.setPassword(
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                        .encode("password123"));

        loginRequest.setEmail("ramesh@gmail.com");

        when(sellerRepository.findByEmailIgnoreCase("ramesh@gmail.com"))
                .thenReturn(Optional.of(seller));

        ResponseEntity<Object> response =
                registrationController.loginSeller(loginRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertInstanceOf(LoginResponse.class, response.getBody());
    }

    @Test
    void loginSellerWhenEmailDoesNotExist() {
        loginRequest.setEmail("ramesh@gmail.com");

        when(sellerRepository.findByEmailIgnoreCase("ramesh@gmail.com"))
                .thenReturn(Optional.empty());

        ResponseEntity<Object> response =
                registrationController.loginSeller(loginRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void loginSellerWithWrongPassword() {
        Seller seller = new Seller();
        seller.setPassword(
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                        .encode("differentPassword"));

        loginRequest.setEmail("ramesh@gmail.com");

        when(sellerRepository.findByEmailIgnoreCase("ramesh@gmail.com"))
                .thenReturn(Optional.of(seller));

        ResponseEntity<Object> response =
                registrationController.loginSeller(loginRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}
