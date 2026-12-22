
package com.kissanSetu.backend.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kissanSetu.backend.dto.CustomerRegistrationRequest;
import com.kissanSetu.backend.dto.LoginRequest;
import com.kissanSetu.backend.dto.LoginResponse;
import com.kissanSetu.backend.dto.SellerRegistrationRequest;
import com.kissanSetu.backend.entity.Customer;
import com.kissanSetu.backend.entity.Seller;
import com.kissanSetu.backend.repository.CustomerRepository;
import com.kissanSetu.backend.repository.SellerRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class RegistrationController {

    private static final String MESSAGE_KEY = "message";
    private static final String INVALID_EMAIL_OR_PASSWORD =
            "Invalid email or password.";
    private static final String EMAIL_ALREADY_REGISTERED =
            "Email is already registered.";

    private final CustomerRepository customerRepository;
    private final SellerRepository sellerRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public RegistrationController(
            CustomerRepository customerRepository,
            SellerRepository sellerRepository) {

        this.customerRepository = customerRepository;
        this.sellerRepository = sellerRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // Customer registration
    @PostMapping("/register/customer")
    public ResponseEntity<Map<String, String>> registerCustomer(
            @Valid @RequestBody CustomerRegistrationRequest request) {

        String email = request.getEmail().trim();

        if (customerRepository.existsByEmailIgnoreCase(email)
                || sellerRepository.existsByEmailIgnoreCase(email)) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(createMessage(EMAIL_ALREADY_REGISTERED));
        }

        Customer customer = new Customer();
        customer.setFullName(request.getFullName().trim());
        customer.setEmail(email);
        customer.setPhone(request.getPhone());
        customer.setDeliveryLocation(request.getDeliveryLocation());
        customer.setPassword(
                passwordEncoder.encode(request.getPassword()));

        customerRepository.save(customer);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createMessage(
                        "Customer registered successfully."));
    }

    // Seller registration
    @PostMapping("/register/seller")
    public ResponseEntity<Map<String, String>> registerSeller(
            @Valid @RequestBody SellerRegistrationRequest request) {

        String email = request.getEmail().trim();

        if (sellerRepository.existsByEmailIgnoreCase(email)
                || customerRepository.existsByEmailIgnoreCase(email)) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(createMessage(EMAIL_ALREADY_REGISTERED));
        }

        Seller seller = new Seller();
        seller.setFullName(request.getFullName().trim());
        seller.setEmail(email);
        seller.setPhone(request.getPhone());
        seller.setFarmName(request.getFarmName());
        seller.setFarmLocation(request.getFarmLocation());
        seller.setPassword(
                passwordEncoder.encode(request.getPassword()));

        sellerRepository.save(seller);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createMessage(
                        "Seller registered successfully."));
    }

    // Customer login
    @PostMapping("/login/customer")
    public ResponseEntity<Object> loginCustomer(
            @Valid @RequestBody LoginRequest loginData) {

        Optional<Customer> customerResult =
                customerRepository.findByEmailIgnoreCase(
                        loginData.getEmail().trim());

        if (customerResult.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createMessage(INVALID_EMAIL_OR_PASSWORD));
        }

        Customer customer = customerResult.get();

        if (!passwordEncoder.matches(
                loginData.getPassword(),
                customer.getPassword())) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createMessage(INVALID_EMAIL_OR_PASSWORD));
        }

        LoginResponse response = new LoginResponse(
                "Customer login successful.",
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getDeliveryLocation(),
                null,
                null);

        return ResponseEntity.ok(response);
    }

    // Seller login
    @PostMapping("/login/seller")
    public ResponseEntity<Object> loginSeller(
            @Valid @RequestBody LoginRequest loginData) {

        Optional<Seller> sellerResult =
                sellerRepository.findByEmailIgnoreCase(
                        loginData.getEmail().trim());

        if (sellerResult.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createMessage(INVALID_EMAIL_OR_PASSWORD));
        }

        Seller seller = sellerResult.get();

        if (!passwordEncoder.matches(
                loginData.getPassword(),
                seller.getPassword())) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createMessage(INVALID_EMAIL_OR_PASSWORD));
        }

        LoginResponse response = new LoginResponse(
                "Seller login successful.",
                seller.getId(),
                seller.getFullName(),
                seller.getEmail(),
                null,
                seller.getFarmName(),
                seller.getFarmLocation());

        return ResponseEntity.ok(response);
    }

    // Common response message
    private Map<String, String> createMessage(String message) {
        return Map.of(MESSAGE_KEY, message);
    }
}
