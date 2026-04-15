package com.practice.order.config

import com.practice.common.config.RabbitMQConstants
import org.springframework.amqp.core.Binding
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.Queue
import org.springframework.amqp.core.TopicExchange
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitMQConfig {

    @Bean
    fun orderExchange(): TopicExchange = TopicExchange(RabbitMQConstants.ORDER_EXCHANGE)

    @Bean
    fun orderPaymentQueue(): Queue = Queue(RabbitMQConstants.ORDER_QUEUE, true)

    @Bean
    fun orderPaymentBinding(orderExchange: TopicExchange, orderPaymentQueue: Queue): Binding =
        BindingBuilder.bind(orderPaymentQueue).to(orderExchange).with(RabbitMQConstants.ORDER_ROUTING_KEY)
}
