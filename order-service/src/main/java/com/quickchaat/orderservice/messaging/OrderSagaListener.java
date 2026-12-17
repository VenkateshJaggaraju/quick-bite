package com.quickchaat.orderservice.messaging;


import com.quickchaat.common.common.Events.*;
import com.quickchaat.orderservice.service.OrderService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OrderSagaListener {
    @Autowired
    private OrderService orderService;

    @RabbitListener(queues = RabbitConfig.Q_INV_OK)
    void on(InventoryReserved event) {
        orderService.onInventoryReserved(event);
    }

    @RabbitListener(queues = RabbitConfig.Q_INV_FAIL)
    void on(InventoryReservationFailed event) {
        orderService.onInventoryFailed(event);
    }

    @RabbitListener(queues = RabbitConfig.Q_PAY_OK)
    void on(PaymentSuccessful event) {
        orderService.onPaymentSuccessful(event);
    }

    @RabbitListener(queues = RabbitConfig.Q_DLV_ASSIGNED)
    void on(DeliveryAssigned event) {
        orderService.onDeliveryAssigned(event);
    }

    @RabbitListener(queues = RabbitConfig.Q_PICKED)
    void on(OrderPickedUp event) {
        orderService.onPickedUp(event);
    }

    @RabbitListener(queues = RabbitConfig.Q_DELIVERED)
    void on(OrderDelivered event) {
        orderService.onDelivered(event);
    }

    @RabbitListener(queues = RabbitConfig.Q_PAY_FAIL)
    void on(PaymentFailed event) {
        orderService.onPaymentFailed(event);
    }
}
