package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {
     List<Order> findByUsername(String username);
     List<Order> findByStatus(OrderStatus status);
     List<Order> findTop10ByOrderByOrderDateDesc();
     @Query(
        value = "SELECT DATE(o.order_date) as orderDay, COUNT(*) as orderCount " +
                "FROM orders o " +
                "WHERE o.order_date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
                "GROUP BY DATE(o.order_date) " +
                "ORDER BY DATE(o.order_date) ASC",
        nativeQuery = true
    )
    List<Object[]> findLast7DaysOrdersGrouped();
}
