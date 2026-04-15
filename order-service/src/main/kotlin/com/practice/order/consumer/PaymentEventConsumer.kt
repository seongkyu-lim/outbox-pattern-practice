package com.practice.order.consumer

import com.fasterxml.jackson.databind.ObjectMapper
import com.practice.common.config.RabbitMQConstants
import com.practice.common.event.PaymentEvent
import com.practice.order.domain.OrderService
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component

@Component
class PaymentEventConsumer(
    private val orderService: OrderService,
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @RabbitListener(queues = [RabbitMQConstants.PAYMENT_QUEUE])
    fun handlePaymentEvent(message: String) {
        val event = objectMapper.readValue(message, PaymentEvent::class.java)
        log.info("Received payment event: type={}, orderId={}", event.eventType, event.orderId)
        orderService.handlePaymentEvent(event)
    }
}
