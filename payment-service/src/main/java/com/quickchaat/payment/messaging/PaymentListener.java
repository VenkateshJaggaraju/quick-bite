package com.quickchaat.payment.messaging;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickchaat.common.common.Events.*;
import com.quickchaat.common.common.Topology;
import com.quickchaat.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
class PaymentRabbitConfig {
    @Bean
    Declarables paymentQueues(TopicExchange exchange) {
        Queue queue = QueueBuilder.durable("payment.order-cancelled.queue").build();
        return new Declarables(queue, BindingBuilder.bind(queue).to(exchange).with(Topology.ORDER_CANCELLED));
    }
}

@Component
@RequiredArgsConstructor
class PaymentListener {
    @Autowired
    private PaymentService paymentService;

    @RabbitListener(queues = "payment.order-cancelled.queue")
    void on(OrderCancelled event) {
        if (event.refundRequired()) paymentService.refundForOrder(event.orderId());
    }
}
