package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dto.Statistics;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;

import lombok.NoArgsConstructor;

@Service
@NoArgsConstructor
public class DashboardService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private  OrderRepository orderRepository;
    

    public Statistics getStaticsCounts(){

        Double revenue = (double) orderRepository.findByStatus(OrderStatus.CONFIRMED).size();

        Statistics statistics = new Statistics((int) userRepository.count(),(int) productRepository.count(), (int) orderRepository.count(), revenue);

        return statistics;
    }

    public List<Order> getLast10Orders() {
        return orderRepository.findTop10ByOrderByOrderDateDesc();
    }

    public List<Object[]> getLast7DaysOrders(){
        List<Object[]> ordersPerDay = orderRepository.findLast7DaysOrdersGrouped();
        return ordersPerDay;
    }
}
