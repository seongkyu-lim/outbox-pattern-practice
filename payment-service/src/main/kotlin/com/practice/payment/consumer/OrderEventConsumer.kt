package com.practice.payment.consumer

import com.fasterxml.jackson.databind.ObjectMapper
import com.practice.common.config.RabbitMQConstants
import com.practice.common.event.OrderEvent
import com.practice.common.event.OrderEventType
import com.practice.payment.domain.Payment
import com.practice.payment.domain.PaymentRepository
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component

@Component
class OrderEventConsumer(
    private val paymentRepository: PaymentRepository,
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @RabbitListener(queues = [RabbitMQConstants.ORDER_QUEUE])
    fun handleOrderEvent(message: String) {
        val event = objectMapper.readValue(message, OrderEvent::class.java)
        log.info("Received order event: type={}, orderId={}", event.eventType, event.orderId)

        when (event.eventType) {
            OrderEventType.ORDER_CREATED -> processPayment(event)
            OrderEventType.ORDER_CANCELLED -> log.info("Order cancelled: orderId={}", event.orderId)
        }
    }

    private fun processPayment(event: OrderEvent) {
        val payment = Payment(
            orderId = event.orderId,
            userId = event.userId,
            amount = event.amount
        )
        paymentRepository.save(payment)
        log.info("Payment processed: orderId={}, amount={}", event.orderId, event.amount)
    }
}
