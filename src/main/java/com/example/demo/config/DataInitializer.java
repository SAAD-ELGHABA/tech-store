package com.example.demo.config;


import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.entity.Product;
import com.example.demo.entity.ProductType;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;

import java.math.BigDecimal;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initAdminUser();
        initProducts();
    }
    
    private void initAdminUser(String... args) {
        // Créer un utilisateur admin par défaut s'il n'existe pas
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("admin123")); // Mot de passe par défaut
            admin.setRoles(Set.of(Role.ADMIN));

            userRepository.save(admin);
            System.out.println("✅ Utilisateur admin créé : username='admin', password='admin123'");
        } else {
            System.out.println("ℹ️  Utilisateur admin existe déjà.");
        }
    }

    private void initProducts() {
        long count = productRepository.count();
        if (count == 0) {
            Random random = new Random();

            IntStream.rangeClosed(1, 100).forEach(i -> {
                Product product = new Product();
                product.setProductType(ProductType.values()[random.nextInt(ProductType.values().length)]);
                product.setBrand("Brand_" + i);
                product.setModel("Model_" + i);
                product.setYear(2000 + random.nextInt(26)); 
                product.setPrice(BigDecimal.valueOf(100 + random.nextInt(9000)));

                productRepository.save(product);
            });

            System.out.println("✅ 100 produits ont été créés dans la base de données !");
        } else {
            System.out.println("ℹ️  Produits déjà existants (" + count + " en base).");
        }
    }
}
