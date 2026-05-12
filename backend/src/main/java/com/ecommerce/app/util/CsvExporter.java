package com.ecommerce.app.util;

import com.ecommerce.app.model.Order;
import com.ecommerce.app.model.Product;
import com.ecommerce.app.repository.OrderRepository;
import com.ecommerce.app.repository.ProductRepository;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CsvExporter {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public byte[] exportOrders() {
        List<Order> orders = orderRepository.findAll();
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             CSVWriter writer = new CSVWriter(new OutputStreamWriter(baos))) {

            writer.writeNext(new String[]{"Order Number", "Customer Email", "Status", "Subtotal", "Discount", "Tax", "Shipping", "Total", "Coupon", "Created At"});
            for (Order o : orders) {
                writer.writeNext(new String[]{
                        o.getOrderNumber(), o.getUser().getEmail(), o.getStatus().name(),
                        o.getSubtotal().toString(), o.getDiscountAmount().toString(),
                        o.getTaxAmount().toString(), o.getShippingFee().toString(),
                        o.getTotalAmount().toString(), o.getCouponCode() != null ? o.getCouponCode() : "",
                        o.getCreatedAt().toString()
                });
            }
            writer.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to export orders CSV", e);
        }
    }

    public byte[] exportProducts() {
        List<Product> products = productRepository.findAll();
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             CSVWriter writer = new CSVWriter(new OutputStreamWriter(baos))) {

            writer.writeNext(new String[]{"ID", "Name", "Price", "Discount %", "Stock", "Category", "Seller", "Rating", "Total Sold", "Active", "Created At"});
            for (Product p : products) {
                if (p.isDeleted()) continue;
                writer.writeNext(new String[]{
                        p.getId().toString(), p.getName(), p.getPrice().toString(),
                        p.getDiscountPercent().toString(), String.valueOf(p.getStockQuantity()),
                        p.getCategory() != null ? p.getCategory().getName() : "",
                        p.getSeller().getEmail(), p.getAverageRating().toString(),
                        String.valueOf(p.getTotalSold()), String.valueOf(p.isActive()),
                        p.getCreatedAt().toString()
                });
            }
            writer.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to export products CSV", e);
        }
    }
}
