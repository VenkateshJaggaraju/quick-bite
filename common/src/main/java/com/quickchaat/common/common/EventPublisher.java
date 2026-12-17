package com.quickchaat.common.common;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class EventPublisher {

    private final RabbitTemplate rabbitMQ;

    public EventPublisher(RabbitTemplate rabbitMQ) {
        this.rabbitMQ = rabbitMQ;
    }

    /**
     * Publishes after the surrounding DB transaction commits, so consumers never see uncommitted state.
     */
    public void publish(String routingKey, Object event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    rabbitMQ.convertAndSend(Topology.EXCHANGE, routingKey, event);
                }
            });
        } else {
            rabbitMQ.convertAndSend(Topology.EXCHANGE, routingKey, event);
        }
    }
}
