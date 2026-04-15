package com.practice.payment.consumer

import com.fasterxml.jackson.databind.ObjectMapper
import com.practice.common.config.RabbitMQConstants
import com.practice.common.event.OrderEvent
import com.practice.payment.domain.PaymentService
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component

@Component
class OrderEventConsumer(
    private val paymentService: PaymentService,
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @RabbitListener(queues = [RabbitMQConstants.ORDER_QUEUE])
    fun handleOrderEvent(message: String) {
        val event = objectMapper.readValue(message, OrderEvent::class.java)
        log.info("Received order event: type={}, orderId={}", event.eventType, event.orderId)
        paymentService.processOrderEvent(event)
    }
}
