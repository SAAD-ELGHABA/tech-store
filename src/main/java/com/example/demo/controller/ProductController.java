package com.example.demo.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Product;
import com.example.demo.entity.ProductType;
import com.example.demo.repository.ProductRepository;
import com.example.demo.specifications.ProductSpecifications;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository  productRepository;

    @GetMapping("/")
    public String index(
            @RequestParam(defaultValue = "0") int page, 
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ProductType productType,Model model,            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {

        Pageable pageable = PageRequest.of(page, 10, Sort.by("id").descending());

        Specification<Product> spec = ProductSpecifications.hasKeyword(keyword)
                .and(ProductSpecifications.hasType(productType))
                .and(ProductSpecifications.hasMinPrice(minPrice))
                .and(ProductSpecifications.hasMaxPrice(maxPrice));

        Page<Product> productPage = productRepository.findAll(spec, pageable);

        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedType", productType);
        model.addAttribute("types", ProductType.values());
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);

        return "index";
    }
   
    @GetMapping("/product/new")
    public String newProduct(Model model,RedirectAttributes redirectAttributes) {
        model.addAttribute("product", new Product());
        model.addAttribute("types", ProductType.values());
        return "products/newProduct";
    }

    @PostMapping("/product")
    public String saveProduct(@Valid @ModelAttribute("product") Product product, BindingResult bindingResult, Model model, @RequestParam("photoFile") MultipartFile photoFile,RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("types", ProductType.values());
            return "products/newProduct";
        }
         if (!photoFile.isEmpty()) {
        try {
            String fileName = savePhoto(photoFile);
            product.setPhoto(fileName);
        } catch (Exception e) {
            model.addAttribute("types", ProductType.values());
            model.addAttribute("photoError", "Erreur lors de l'upload : " + e.getMessage());
            return "products/newProduct";
        }
    }
    redirectAttributes.addFlashAttribute("successMessage","Product created successfully !");

    productRepository.save(product);
    return "redirect:/";
}

    @GetMapping("/product/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produit invalide : " + id));
        model.addAttribute("product", product);
        model.addAttribute("types", ProductType.values());
        return "products/editProduct";
    }

    @PostMapping("/product/{id}")
    public String updateProduct(@PathVariable Long id,
            @Valid @ModelAttribute("product") Product product,
            BindingResult bindingResult,
            @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("types", ProductType.values());
            return "products/editProduct";
        }
        if (photoFile != null && !photoFile.isEmpty()) {
        try {
            String fileName = savePhoto(photoFile);
            product.setPhoto(fileName);
        } catch (Exception e) {
            model.addAttribute("types", ProductType.values());
            model.addAttribute("photoError", "Erreur lors de l'upload : " + e.getMessage());
            return "products/newProduct";
        }
    }

    productRepository.save(product);
    return "redirect:/";
}

    @GetMapping("/product/delete/{id}")
    public String deleteProduct(@PathVariable Long id, Model model) {
        productRepository.deleteById(id);
        return "redirect:/";
    }

    private String savePhoto(MultipartFile file) throws IOException {
    String contentType = file.getContentType();
    if (contentType == null || !contentType.startsWith("image/")) {
        throw new IllegalArgumentException("Le fichier doit être une image.");
    }

    String extension = "";
    String originalFileName = file.getOriginalFilename();
    if (originalFileName != null && originalFileName.contains(".")) {
        extension = originalFileName.substring(originalFileName.lastIndexOf("."));
    }
    String fileName = "product_" + UUID.randomUUID().toString() + extension;

    Path uploadPath = Paths.get("src/main/resources/static/images/products/");
    if (!Files.exists(uploadPath)) {
        Files.createDirectories(uploadPath);
    }

    Path filePath = uploadPath.resolve(fileName);
    Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

    return fileName;
}

}
