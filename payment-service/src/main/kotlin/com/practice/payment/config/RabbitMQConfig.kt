package com.practice.payment.config

import com.practice.common.config.RabbitMQConstants
import org.springframework.amqp.core.Binding
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.Queue
import org.springframework.amqp.core.TopicExchange
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitMQConfig {

    // Order -> Payment (주문 이벤트 수신)
    @Bean
    fun orderExchange(): TopicExchange = TopicExchange(RabbitMQConstants.ORDER_EXCHANGE)

    @Bean
    fun orderPaymentQueue(): Queue = Queue(RabbitMQConstants.ORDER_QUEUE, true)

    @Bean
    fun orderPaymentBinding(orderExchange: TopicExchange, orderPaymentQueue: Queue): Binding =
        BindingBuilder.bind(orderPaymentQueue).to(orderExchange).with(RabbitMQConstants.ORDER_ROUTING_KEY)

    // Payment -> Order (결제 결과 발행)
    @Bean
    fun paymentExchange(): TopicExchange = TopicExchange(RabbitMQConstants.PAYMENT_EXCHANGE)

    @Bean
    fun paymentOrderQueue(): Queue = Queue(RabbitMQConstants.PAYMENT_QUEUE, true)

    @Bean
    fun paymentOrderBinding(paymentExchange: TopicExchange, paymentOrderQueue: Queue): Binding =
        BindingBuilder.bind(paymentOrderQueue).to(paymentExchange).with(RabbitMQConstants.PAYMENT_ROUTING_KEY)
}
