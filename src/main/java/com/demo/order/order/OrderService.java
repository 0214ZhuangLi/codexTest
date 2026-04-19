package com.demo.order.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final Duration paymentTimeout;

    public OrderService(
            OrderRepository orderRepository,
            @org.springframework.beans.factory.annotation.Value("${order.payment-timeout:PT30M}") String paymentTimeout
    ) {
        this.orderRepository = orderRepository;
        this.paymentTimeout = Duration.parse(paymentTimeout);
    }

    @Transactional
    public Order createOrder() {
        return orderRepository.save(new Order(OrderStatus.CREATED, java.time.Instant.now()));
    }

    @Transactional(readOnly = true)
    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional
    public Order payOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new InvalidOrderStateException(id, order.getStatus(), OrderStatus.CREATED);
        }

        order.markPaid();
        return order;
    }

    @Transactional
    public int closeExpiredCreatedOrders(Instant now) {
        Instant deadline = now.minus(paymentTimeout);
        List<Order> expiredOrders = orderRepository.findByStatusAndCreatedAtBefore(OrderStatus.CREATED, deadline);
        expiredOrders.forEach(Order::markClosed);
        return expiredOrders.size();
    }
}
