
package com.kissanSetu.backend.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.kissanSetu.backend.dto.ProductRequest;
import com.kissanSetu.backend.dto.ProductResponse;
import com.kissanSetu.backend.entity.Product;
import com.kissanSetu.backend.repository.ProductRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:5173")
@Validated
public class ProductController {

    private static final String MESSAGE_KEY = "message";

    private static final Path UPLOAD_DIRECTORY =
            Paths.get("uploads", "products")
                    .toAbsolutePath()
                    .normalize();

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Upload product image
    @PostMapping(
            value = "/upload-image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Map<String, String>> uploadImage(
            @RequestParam("file") MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(MESSAGE_KEY, "Please select an image."));
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            return ResponseEntity.badRequest()
                    .body(Map.of(MESSAGE_KEY,
                            "Image size must not exceed 5 MB."));
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equals("image/jpeg")
                        || contentType.equals("image/png")
                        || contentType.equals("image/webp"))) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            MESSAGE_KEY,
                            "Only JPG, PNG and WEBP images are allowed."
                    ));
        }

        String extension;

        if ("image/jpeg".equals(contentType)) {
            extension = ".jpg";
        } else if ("image/png".equals(contentType)) {
            extension = ".png";
        } else {
            extension = ".webp";
        }

        try {
            Files.createDirectories(UPLOAD_DIRECTORY);

            String fileName = UUID.randomUUID() + extension;

            Path destination = UPLOAD_DIRECTORY
                    .resolve(fileName)
                    .normalize();

            if (!destination.startsWith(UPLOAD_DIRECTORY)) {
                return ResponseEntity.badRequest()
                        .body(Map.of(MESSAGE_KEY, "Invalid file name."));
            }

            Files.copy(file.getInputStream(), destination);

            String imageUrl = ServletUriComponentsBuilder
                    .fromCurrentContextPath()
                    .path("/uploads/products/")
                    .path(fileName)
                    .toUriString();

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("imageUrl", imageUrl));

        } catch (IOException _) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(MESSAGE_KEY, "Unable to upload image."));
        }
    }

    // Get all products
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {

        List<ProductResponse> products = productRepository.findAll()
                .stream()
                .map(ProductResponse::new)
                .toList();

        return ResponseEntity.ok(products);
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long id) {

        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(new ProductResponse(product));
    }

    // Add new product
    @PostMapping
    public ResponseEntity<ProductResponse> addProduct(
            @Valid @RequestBody ProductRequest request) {

        Product product = new Product();

        copyProductDetails(request, product);

        product.setId(null);
        product.setSold(false);

        Product savedProduct = productRepository.save(product);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ProductResponse(savedProduct));
    }

    // Update existing product
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        copyProductDetails(request, product);

        // A valid update always has stock above zero, so the product is on sale again
        product.setSold(false);

        Product savedProduct = productRepository.save(product);

        return ResponseEntity.ok(new ProductResponse(savedProduct));
    }

    // Mark product as sold
    @PatchMapping("/{id}/sold")
    public ResponseEntity<ProductResponse> markProductAsSold(
            @PathVariable Long id) {

        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        product.setSold(true);

        Product savedProduct = productRepository.save(product);

        return ResponseEntity.ok(new ProductResponse(savedProduct));
    }

    // Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id) {

        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        productRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // Copy request DTO details into product entity
    private void copyProductDetails(
            ProductRequest request,
            Product product) {

        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setUnit(request.getUnit());
        product.setImageUrl(request.getImageUrl());
        product.setFarmerName(request.getFarmerName());
        product.setLocation(request.getLocation());
        product.setAvailableQuantity(request.getAvailableQuantity());
    }
}
