package com.ecommerce.app.util;

import com.ecommerce.app.dto.OrderDto;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

@Component
public class InvoiceGenerator {

    public byte[] generateInvoice(OrderDto.OrderResponse order) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(document, baos);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 24, Font.BOLD, new Color(99, 102, 241));
            Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.HELVETICA, 10, Font.NORMAL);
            Font smallFont = new Font(Font.HELVETICA, 8, Font.NORMAL, Color.GRAY);

            // Header
            Paragraph title = new Paragraph("ShopVerse", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph invoice = new Paragraph("INVOICE", new Font(Font.HELVETICA, 16, Font.BOLD));
            invoice.setAlignment(Element.ALIGN_CENTER);
            invoice.setSpacingAfter(20);
            document.add(invoice);

            // Order info
            document.add(new Paragraph("Order #: " + order.getOrderNumber(), headerFont));
            document.add(new Paragraph("Date: " + order.getCreatedAt(), normalFont));
            document.add(new Paragraph("Status: " + order.getStatus(), normalFont));
            document.add(new Paragraph(" "));

            // Items table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4, 1, 2, 2});

            String[] headers = {"Product", "Qty", "Unit Price", "Total"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(243, 244, 246));
                cell.setPadding(8);
                table.addCell(cell);
            }

            for (OrderDto.OrderItemResponse item : order.getItems()) {
                table.addCell(new Phrase(item.getProductName() + (item.getVariantInfo() != null ? "\n" + item.getVariantInfo() : ""), normalFont));
                table.addCell(new Phrase(String.valueOf(item.getQuantity()), normalFont));
                table.addCell(new Phrase("₹" + item.getUnitPrice(), normalFont));
                table.addCell(new Phrase("₹" + item.getTotalPrice(), normalFont));
            }
            document.add(table);
            document.add(new Paragraph(" "));

            // Summary
            PdfPTable summary = new PdfPTable(2);
            summary.setWidthPercentage(50);
            summary.setHorizontalAlignment(Element.ALIGN_RIGHT);

            addSummaryRow(summary, "Subtotal:", "₹" + order.getSubtotal(), normalFont);
            if (order.getDiscountAmount() != null && order.getDiscountAmount().signum() > 0) {
                addSummaryRow(summary, "Discount:", "-₹" + order.getDiscountAmount(), normalFont);
            }
            addSummaryRow(summary, "Tax (GST 18%):", "₹" + order.getTaxAmount(), normalFont);
            addSummaryRow(summary, "Shipping:", "₹" + order.getShippingFee(), normalFont);
            addSummaryRow(summary, "Total:", "₹" + order.getTotalAmount(), headerFont);
            document.add(summary);

            // Footer
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Thank you for shopping with ShopVerse!", smallFont));

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate invoice PDF", e);
        }

        return baos.toByteArray();
    }

    private void addSummaryRow(PdfPTable table, String label, String value, Font font) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, font));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        labelCell.setPadding(4);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, font));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        valueCell.setPadding(4);
        table.addCell(valueCell);
    }
}
