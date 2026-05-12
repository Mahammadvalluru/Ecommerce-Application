package com.ecommerce.app.service;

import com.ecommerce.app.dto.AdminDto;
import com.ecommerce.app.model.Product;
import com.ecommerce.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public AdminDto.DashboardStats getDashboardStats() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);

        BigDecimal totalRevenue = orderRepository.sumTotalRevenue();
        long totalOrders = orderRepository.count();
        long ordersToday = orderRepository.countOrdersSince(todayStart);
        long newUsersToday = userRepository.countNewUsersSince(todayStart);

        List<Product> lowStockProducts = productRepository.findLowStockProducts(10);
        List<AdminDto.LowStockAlert> lowStockAlerts = lowStockProducts.stream()
                .map(p -> AdminDto.LowStockAlert.builder().productId(p.getId()).productName(p.getName()).stockQuantity(p.getStockQuantity()).build())
                .collect(Collectors.toList());

        List<Object[]> statusCounts = orderRepository.countByStatusGrouped();
        Map<String, Long> ordersByStatus = new LinkedHashMap<>();
        for (Object[] row : statusCounts) {
            ordersByStatus.put(row[0].toString(), (Long) row[1]);
        }

        return AdminDto.DashboardStats.builder()
                .totalRevenue(totalRevenue).totalOrders(totalOrders).ordersToday(ordersToday)
                .newUsersToday(newUsersToday).lowStockAlerts(lowStockAlerts).ordersByStatus(ordersByStatus).build();
    }

    public AdminDto.SalesReport getSalesReport(LocalDate from, LocalDate to) {
        LocalDateTime fromDt = from.atStartOfDay();
        LocalDateTime toDt = to.atTime(LocalTime.MAX);

        BigDecimal totalRevenue = orderRepository.sumRevenueBetween(fromDt, toDt);
        long totalOrders = orderRepository.countOrdersSince(fromDt);

        List<Object[]> revenueData = orderRepository.revenueByDate(fromDt, toDt);
        List<AdminDto.RevenueByDate> revenueByDate = revenueData.stream()
                .map(r -> AdminDto.RevenueByDate.builder().date(r[0].toString()).revenue((BigDecimal) r[1]).build())
                .collect(Collectors.toList());

        List<Object[]> topData = orderItemRepository.findTopSellingProducts(PageRequest.of(0, 10));
        List<AdminDto.TopProduct> topProducts = topData.stream()
                .map(r -> AdminDto.TopProduct.builder().productName((String) r[0]).totalQuantity(((Number) r[1]).longValue()).totalRevenue((BigDecimal) r[2]).build())
                .collect(Collectors.toList());

        return AdminDto.SalesReport.builder()
                .totalRevenue(totalRevenue).totalOrders(totalOrders)
                .revenueByDate(revenueByDate).topProducts(topProducts).build();
    }
}
