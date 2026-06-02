package com.example.it211_session08_bai1.repository;

import com.example.it211_session08_bai1.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySku(String sku);

    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.quantity = p.quantity + :delta WHERE p.sku = :sku")
    int updateQuantityBySku(@Param("sku") String sku, @Param("delta") int delta);
}
