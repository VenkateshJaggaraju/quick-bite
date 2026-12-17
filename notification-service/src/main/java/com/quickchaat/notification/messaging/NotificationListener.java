package com.quickchaat.notification.messaging;

import com.quickchaat.common.common.Events;
import com.quickchaat.common.common.Events.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.quickchaat.common.common.Topology;
import com.quickchaat.notification.service.NotificationService;

import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
class NotificationRabbitConfig {
    @Bean
    Declarables notificationQueues(TopicExchange exchange) {
        List<Declarable> declarables = new ArrayList<>();
        for (String[] p : new String[][]{
                {"notification.payment-initiated.q", Topology.PAYMENT_INITIATED}, {"notification.order-confirmed.q", Topology.ORDER_CONFIRMED},
                {"notification.order-cancelled.q", Topology.ORDER_CANCELLED}, {"notification.status-changed.q", Topology.ORDER_STATUS_CHANGED},
                {"notification.delivery-assigned.q", Topology.DELIVERY_ASSIGNED}, {"notification.picked-up.q", Topology.ORDER_PICKED_UP},
                {"notification.delivered.q", Topology.ORDER_DELIVERED}}) {
            Queue queue = QueueBuilder.durable(p[0]).build();
            declarables.add(queue);
            declarables.add(BindingBuilder.bind(queue).to(exchange).with(p[1]));
        }
        return new Declarables(declarables);
    }
}

@Component
@RequiredArgsConstructor
class NotificationListener {
    @Autowired
    private NotificationService notificationService;

    private static String ref(java.util.UUID id) {
        return "#" + id.toString().substring(0, 8);
    }

    @RabbitListener(queues = "notification.payment-initiated.q")
    void on(PaymentInitiated event) {
        notificationService.send(event.customerId(), "PAYMENT", "Complete your payment", "Pay " + event.amount() + " to confirm order " +
                ref(event.orderId()) + ".");
    }

    @RabbitListener(queues = "notification.order-confirmed.q")
    void on(OrderConfirmed event) {
        notificationService.send(event.customerId(), "ORDER", "Order confirmed", "Payment received. The restaurant has been notified of order " +
                ref(event.orderId()) + ".");
    }

    @RabbitListener(queues = "notification.order-cancelled.q")
    void on(OrderCancelled event) {
        notificationService.send(event.customerId(), "ORDER", "Order cancelled", ref(event.orderId()) + " was cancelled: " +
                event.reason() + (event.refundRequired() ? " Your refund is on its way." : ""));
    }

    @RabbitListener(queues = "notification.status-changed.q")
    void on(OrderStatusChanged event) {
        notificationService.send(event.customerId(), "ORDER", "Order update", ref(event.orderId()) + " is now " +
                event.status().toLowerCase().replace('_', ' ') + ".");
    }

    @RabbitListener(queues = "notification.delivery-assigned.q")
    void on(DeliveryAssigned event) {
        notificationService.send(event.customerId(), "DELIVERY", "Courier assigned", "A delivery partner will pick up order " +
                ref(event.orderId()) + " shortly.");
    }

    @RabbitListener(queues = "notification.picked-up.q")
    void on(OrderPickedUp event) {
        notificationService.send(event.customerId(), "DELIVERY", "On the way", "Order " + ref(event.orderId()) + " has been picked up.");
    }

    @RabbitListener(queues = "notification.delivered.q")
    void on(OrderDelivered event) {
        notificationService.send(event.customerId(), "DELIVERY", "Delivered", "Order " + ref(event.orderId()) + " has arrived. Enjoy your meal!");
    }
}
