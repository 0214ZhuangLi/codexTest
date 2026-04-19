package com.demo.order.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class OrderServiceTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void shouldCloseOnlyExpiredCreatedOrders() {
        OrderService orderService = new OrderService(orderRepository, "PT30M");
        Instant now = Instant.parse("2026-04-19T12:00:00Z");

        Order expiredCreatedOrder = orderRepository.save(
                new Order(OrderStatus.CREATED, now.minusSeconds(31 * 60L))
        );
        Order nonExpiredCreatedOrder = orderRepository.save(
                new Order(OrderStatus.CREATED, now.minusSeconds(10 * 60L))
        );
        Order expiredPaidOrder = new Order(OrderStatus.CREATED, now.minusSeconds(31 * 60L));
        expiredPaidOrder.markPaid();
        expiredPaidOrder = orderRepository.save(expiredPaidOrder);

        int closedCount = orderService.closeExpiredCreatedOrders(now);

        assertThat(closedCount).isEqualTo(1);
        assertThat(orderRepository.findById(expiredCreatedOrder.getId()).orElseThrow().getStatus())
                .isEqualTo(OrderStatus.CLOSED);
        assertThat(orderRepository.findById(nonExpiredCreatedOrder.getId()).orElseThrow().getStatus())
                .isEqualTo(OrderStatus.CREATED);
        assertThat(orderRepository.findById(expiredPaidOrder.getId()).orElseThrow().getStatus())
                .isEqualTo(OrderStatus.PAID);
    }
}
