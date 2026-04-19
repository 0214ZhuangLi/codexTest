package com.demo.order.order;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OrderCloseScheduler {

    private final OrderService orderService;

    public OrderCloseScheduler(OrderService orderService) {
        this.orderService = orderService;
    }

    @Scheduled(fixedDelayString = "${order.close-scan-delay:60000}")
    public void closeExpiredOrders() {
        orderService.closeExpiredCreatedOrders(Instant.now());
    }
}
