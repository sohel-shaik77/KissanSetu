
package com.kissanSetu.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kissanSetu.backend.entity.OrderItem;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByProductId(Long productId);

    List<OrderItem> findByProductFarmerNameIgnoreCase(String farmerName);

    List<OrderItem> findByCustomerOrderCustomerId(Long customerId);

    List<OrderItem> findByStatusIgnoreCase(String status);

    List<OrderItem> findByProductFarmerNameIgnoreCaseAndStatusIgnoreCase(
        String farmerName,
        String status
    );
}
