package com.demo.order.order;

public class InvalidOrderStateException extends RuntimeException {

    public InvalidOrderStateException(Long id, OrderStatus actualStatus, OrderStatus expectedStatus) {
        super("Order " + id + " status is " + actualStatus + ", expected " + expectedStatus);
    }
}
