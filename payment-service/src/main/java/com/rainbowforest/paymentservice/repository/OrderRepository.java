package com.rainbowforest.paymentservice.repository;

import com.rainbowforest.paymentservice.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    Order findByOrderId(String orderId);
}