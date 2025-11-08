package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Product;
import com.example.demo.entity.ProductType;

@Repository
public interface ProductRepository extends JpaRepository<Product , Long> , JpaSpecificationExecutor<Product>{
    Optional<Product> getProductById(Long id);

    Page<Product> findByBrandContainingIgnoreCaseOrModelContainingIgnoreCase(
        String brand, String model, Pageable pageable);

    Page<Product> findByProductType(ProductType productType, Pageable pageable);

    Page<Product> findByBrandContainingIgnoreCaseOrModelContainingIgnoreCaseAndProductType(
        String brand, String model, ProductType productType, Pageable pageable);


    // List<Product> findByBrandContainingIgnoreCaseOrModelContainingIgnoreCase(String brand, String model);
    // List<Product> findByProductType(ProductType productType);
    // List<Product> findByBrandContainingIgnoreCaseOrModelContainingIgnoreCaseAndProductType(
    // String brand, String model, ProductType productType);
}
