package com.quickbite.payment.messaging;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickbite.common.common.Events;
import com.quickbite.common.common.Topology;
import com.quickbite.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
class PaymentRabbitConfig {
    @Bean Declarables paymentQueues(TopicExchange ex) {
        Queue q = QueueBuilder.durable("payment.order-cancelled.q").build();
        return new Declarables(q, BindingBuilder.bind(q).to(ex).with(Topology.ORDER_CANCELLED));
    }
}

@Component @RequiredArgsConstructor
class PaymentListener {
    @Autowired
    private PaymentService payments;
    @RabbitListener(queues = "payment.order-cancelled.q")
    void on(Events.OrderCancelled e) { if (e.refundRequired()) payments.refundForOrder(e.orderId()); }
}
