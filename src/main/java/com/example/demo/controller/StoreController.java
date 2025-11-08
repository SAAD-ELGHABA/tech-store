package com.example.demo.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.repository.ProductRepository;

@Controller
@CrossOrigin("*")
@RequestMapping("/store")
public class StoreController {

    private ProductRepository productRepository;

    @GetMapping("/")
    public String getProductsStore(Model model){
        model.addAttribute("products", productRepository.findAll());
        return "store/index";
    }


}
