
package com.kissanSetu.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kissanSetu.backend.entity.CustomerOrder;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByCustomerId(Long customerId);

    List<CustomerOrder> findByCustomerIdOrderByOrderDateDesc(
        Long customerId
    );
}
