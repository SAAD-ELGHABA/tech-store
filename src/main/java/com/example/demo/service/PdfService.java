package com.example.demo.service;

import com.example.demo.entity.Order;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfService {

    public byte[] generateOrderPdf(Order order) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (PdfWriter writer = new PdfWriter(out);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {

            Paragraph title = new Paragraph("BON DE COMMANDE")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(20)
                    .setFontColor(ColorConstants.BLUE);
            document.add(title);
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Commande n°: " + order.getId()));
            document.add(new Paragraph("Client: " + order.getUsername()));
            document.add(new Paragraph("Date: " + order.getOrderDate()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
            document.add(new Paragraph("Statut: " + order.getStatus().getLabel()));
            document.add(new Paragraph(" "));

            Table table = new Table(2);
            table.addHeaderCell("Détail");
            table.addHeaderCell("Valeur");

            table.addCell("Produit");
            table.addCell(order.getProduct().getBrand() + " " + order.getProduct().getModel());

            table.addCell("Type");
            table.addCell(order.getProduct().getProductType().toString());

            table.addCell("Prix");
            table.addCell(order.getProduct().getPrice().toString() + " €");

            table.addCell("Année");
            table.addCell(order.getProduct().getYear().toString());

            document.add(table);
            document.close();

        } catch (Exception e) {
            throw new RuntimeException("Erreur PDF", e);
        }

        return out.toByteArray();
    }
}
