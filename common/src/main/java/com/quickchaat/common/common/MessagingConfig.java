package com.quickchaat.common.common;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingConfig {
    @Bean
    public TopicExchange eventsExchange() {
        return new TopicExchange(Topology.EXCHANGE, true, false);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter messageConverter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper jacksonMapper = new DefaultJackson2JavaTypeMapper();
        jacksonMapper.setTrustedPackages("com.quickchaat.common");
        messageConverter.setJavaTypeMapper(jacksonMapper);
        return messageConverter;
    }
}
