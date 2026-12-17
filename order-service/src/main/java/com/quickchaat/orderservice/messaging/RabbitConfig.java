package com.quickchaat.orderservice.messaging;

import java.util.ArrayList;
import java.util.List;

import com.quickchaat.common.common.Topology;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String Q_INV_OK = "order.inventory-reserved.queue", Q_INV_FAIL = "order.inventory-failed.queue",
        Q_PAY_OK = "order.payment-successful.queue", Q_PAY_FAIL = "order.payment-failed.queue",
        Q_DLV_ASSIGNED = "order.delivery-assigned.queue", Q_PICKED = "order.picked-up.queue", Q_DELIVERED = "order.delivered.queue";

    @Bean
    Declarables orderQueues(TopicExchange exchange) {
        List<Declarable> declarables = new ArrayList<>();
        bind(declarables, exchange, Q_INV_OK, Topology.INVENTORY_RESERVED);
        bind(declarables, exchange, Q_INV_FAIL, Topology.INVENTORY_FAILED);
        bind(declarables, exchange, Q_PAY_OK, Topology.PAYMENT_SUCCESS);
        bind(declarables, exchange, Q_PAY_FAIL, Topology.PAYMENT_FAILED);
        bind(declarables, exchange, Q_DLV_ASSIGNED, Topology.DELIVERY_ASSIGNED);
        bind(declarables, exchange, Q_PICKED, Topology.ORDER_PICKED_UP);
        bind(declarables, exchange, Q_DELIVERED, Topology.ORDER_DELIVERED);
        return new Declarables(declarables);
    }

    private void bind(List<Declarable> declarables, TopicExchange exchange, String queue, String key) {
        Queue q = QueueBuilder.durable(queue).build();
        declarables.add(q); declarables.add(BindingBuilder.bind(q).to(exchange).with(key));
    }
}
