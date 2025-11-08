package com.example.demo.service;

import java.time.Year;
import java.time.format.DateTimeFormatter;

import com.example.demo.entity.Order;

public class EmailTemplateService {
    

    public static String emailTemplateByDefault(Order order){
        String subject = "✅ Confirmation de votre commande #" + order.getId();

        String formattedDate = order.getOrderDate()
                .format(DateTimeFormatter.ofPattern("dd MMMM yyyy à HH:mm"));

        String productName = order.getProduct() != null ? order.getProduct().getBrand() : "Produit inconnu";
        String productPrice = order.getProduct() != null ? String.valueOf(order.getProduct().getPrice()) : "-";

        return String.format("""
            <!DOCTYPE html>
            <html lang="fr">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Confirmation de commande</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        background-color: #f6f9fc;
                        color: #333333;
                        margin: 0;
                        padding: 0;
                    }
                    .container {
                        max-width: 600px;
                        margin: 30px auto;
                        background-color: #ffffff;
                        border-radius: 8px;
                        box-shadow: 0 2px 8px rgba(0,0,0,0.1);
                        overflow: hidden;
                    }
                    .header {
                        background-color: #2563eb;
                        color: white;
                        text-align: center;
                        padding: 20px 10px;
                    }
                    .header h1 {
                        margin: 0;
                        font-size: 22px;
                    }
                    .content {
                        padding: 30px;
                        line-height: 1.6;
                    }
                    .order-summary {
                        background-color: #f3f4f6;
                        padding: 15px;
                        border-radius: 6px;
                        margin: 20px 0;
                    }
                    .cta {
                        text-align: center;
                        margin-top: 25px;
                    }
                    .cta a {
                        display: inline-block;
                        padding: 12px 24px;
                        background-color: #2563eb;
                        color: white !important;
                        text-decoration: none;
                        border-radius: 6px;
                        font-weight: 600;
                    }
                    .footer {
                        background-color: #f9fafb;
                        text-align: center;
                        padding: 15px;
                        font-size: 13px;
                        color: #6b7280;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Merci pour votre commande !</h1>
                    </div>
                    <div class="content">
                        <p>Bonjour <strong>%s</strong>,</p>
                        <p>Nous avons bien reçu votre commande <strong>#%d</strong>.</p>

                        <div class="order-summary">
                            <p><strong>Détails de la commande :</strong></p>
                            <ul>
                                <li>Produit : %s</li>
                                <li>Prix : %s MAD</li>
                                <li>Date : %s</li>
                                <li>Statut : %s</li>
                            </ul>
                        </div>

                        <p>Votre bon de commande est disponible en pièce jointe au format PDF.</p>
                        <div class="cta">
                            <a href="#">Voir ma commande</a>
                        </div>
                        <p>Merci de votre confiance et à très bientôt 👋</p>
                    </div>
                    <div class="footer">
                        <p>© %d Achraf-Store. Tous droits réservés.</p>
                        <p>Ce message est généré automatiquement, merci de ne pas y répondre.</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            order.getUsername(),
            order.getId(),
            productName,
            productPrice,
            formattedDate,
            order.getStatus(),
            Year.now().getValue()
        );

    }

}
