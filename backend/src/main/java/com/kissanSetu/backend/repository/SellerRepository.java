
package com.kissanSetu.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kissanSetu.backend.entity.Seller;

public interface SellerRepository extends JpaRepository<Seller, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    Optional<Seller> findByEmail(String email);

    Optional<Seller> findByEmailIgnoreCase(String email);
}
