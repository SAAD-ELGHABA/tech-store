package com.example.demo.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Product;
import com.example.demo.entity.ProductType;
import com.example.demo.repository.ProductRepository;
import com.example.demo.specifications.ProductSpecifications;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ExportController {

    private final ProductRepository productRepository;

    @GetMapping("/export/pdf")
    public void exportPdf(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ProductType productType,
            HttpServletResponse response) throws Exception {

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=produits.pdf");

        List<Product> products = getFilteredProducts(keyword, productType);

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        document.add(new Paragraph("Liste des produits", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
        document.add(new Paragraph(" ")); 

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);

        String[] headers = {"ID", "Type", "Marque", "Modèle", "Prix", "Année"};
        for (String h : headers) {
            PdfPCell headerCell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
            headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(headerCell);
        }

        for (Product p : products) {
            table.addCell(p.getId().toString());
            table.addCell(p.getProductType().name());
            table.addCell(p.getBrand());
            table.addCell(p.getModel());
            table.addCell(String.valueOf(p.getPrice()));
            table.addCell(String.valueOf(p.getYear()));
        }

        document.add(table);
        document.close();
    }


    private List<Product> getFilteredProducts(String keyword, ProductType type) {
        Specification<Product> spec = ProductSpecifications.hasKeyword(keyword)
        .and(ProductSpecifications.hasType(type));
        List<Product> productPage = productRepository.findAll(spec);
        return productPage; 
    }

    @GetMapping("/export/excel")
    public void exportExcel(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ProductType productType,
            HttpServletResponse response) throws Exception {

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=produits.xlsx");

        List<Product> products = getFilteredProducts(keyword, productType);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Produits");

        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);

        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Type", "Marque", "Modèle", "Prix", "Année"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNum = 1;
        for (Product p : products) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(p.getId());
            row.createCell(1).setCellValue(p.getProductType().name());
            row.createCell(2).setCellValue(p.getBrand());
            row.createCell(3).setCellValue(p.getModel());
            row.createCell(4).setCellValue(p.getPrice().toString());
            row.createCell(5).setCellValue(p.getYear());
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

}
