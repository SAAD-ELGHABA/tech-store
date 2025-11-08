package com.example.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
@Entity
@Table(name = "products") 
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Le type est obligatoire")
    private ProductType productType;

    @NotBlank(message = "La marque est obligatoire")
    private String brand;

    @NotBlank(message = "Le modèle est obligatoire")
    private String model;

    @Min(value = 1990, message = "Année invalide")
    @Max(value = 2030, message = "Année trop élevée")
    private Integer year;

    @DecimalMin(value = "0.01", message = "Le prix doit être positif")
    private BigDecimal price;

    private String photo; 

    public Product() {}
}
