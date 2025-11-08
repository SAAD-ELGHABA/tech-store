package com.example.demo.controller;
import lombok.RequiredArgsConstructor;

import jakarta.servlet.http.HttpServletResponse;

import java.security.Principal;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Order;
import com.example.demo.entity.Product;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.EmailService;
import com.example.demo.service.EmailTemplateService;
import com.example.demo.service.PdfService;

@Controller
public class OrderController {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PdfService pdfService;
    private final EmailService emailService;
    private final UserRepository userRepository;


    public OrderController(ProductRepository productRepository,
                           OrderRepository orderRepository,
                           PdfService pdfService,EmailService emailService,UserRepository userRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.pdfService = pdfService;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }


    @GetMapping("/my-orders")
    public String myOrders(Model model, Principal principal) {
        String username = principal.getName();

        List<Order> orders = orderRepository.findByUsername(username);

        model.addAttribute("orders", orders);
        
        return "myOrders"; 
    }


    @PostMapping("/order")
    public String placeOrder(@RequestParam Long productId, Authentication authentication,RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        try {
            
            String username = authentication.getName();
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Produit introuvable"));
    
            Order order = new Order(product, username);
            orderRepository.save(order);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Commande #" + order.getId() + " passée avec succès !");
            byte[] pdfBytes = pdfService.generateOrderPdf(order);
            try {
                String htmlBody = EmailTemplateService.emailTemplateByDefault(order);
                emailService.sendEmailWithAttachment(
                        userRepository.findByUsername(username).get().getEmail(), 
                        "✅ Confirmation de votre commande #" + order.getId(),
                        htmlBody,
                        pdfBytes,
                        "bon-commande-" + order.getId() + ".pdf"
                );
                System.out.println("✅ Email envoyé");
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("✅ err email " + e.getMessage());
            }
    
            return "redirect:/orders/confirmation/" + order.getId();
        } catch (Exception e) {
        redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la commande : " + e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/orders/confirmation/{id}")
    public String orderConfirmation(@PathVariable Long id, Model model, Authentication authentication) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Commande introuvable"));

        if (!order.getUsername().equals(authentication.getName())) {
            throw new AccessDeniedException("Accès refusé");
        }

        model.addAttribute("order", order);
        return "orderConfirmation";
    }

    @GetMapping("/orders/{id}/pdf")
    public void downloadOrderPdf(@PathVariable Long id,
                                 Authentication authentication,
                                 HttpServletResponse response) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Connectez-vous pour accéder à cette ressource");
        }

        String currentUsername = authentication.getName();
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Commande introuvable"));

        if (!order.getUsername().equals(currentUsername)) {
            throw new AccessDeniedException("Vous ne pouvez pas accéder à cette commande");
        }

        byte[] pdfBytes = pdfService.generateOrderPdf(order);

        response.setContentType("application/pdf");
        response.setContentLength(pdfBytes.length);
        response.setHeader("Content-Disposition", "attachment; filename=bon-commande-" + id + ".pdf");

        try {
            response.getOutputStream().write(pdfBytes);
            response.getOutputStream().flush();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du téléchargement du PDF", e);
        }
    }
}
