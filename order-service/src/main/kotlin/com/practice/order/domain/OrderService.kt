package com.practice.order.domain

import com.fasterxml.jackson.databind.ObjectMapper
import com.practice.common.event.OrderEvent
import com.practice.common.event.OrderEventType
import com.practice.common.event.PaymentEvent
import com.practice.common.event.PaymentEventType
import com.practice.order.outbox.OutboxEvent
import com.practice.order.outbox.OutboxEventRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val outboxEventRepository: OutboxEventRepository,
    private val processedEventRepository: ProcessedEventRepository,
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun createOrder(userId: Long, amount: BigDecimal): Order {
        val order = orderRepository.save(Order(userId = userId, amount = amount))

        val event = OrderEvent(
            eventId = UUID.randomUUID(),
            eventType = OrderEventType.ORDER_CREATED,
            orderId = order.id,
            userId = order.userId,
            amount = order.amount,
            createdAt = LocalDateTime.now()
        )

        outboxEventRepository.save(
            OutboxEvent(
                aggregateType = "Order",
                aggregateId = order.id,
                eventType = OrderEventType.ORDER_CREATED.name,
                payload = objectMapper.writeValueAsString(event)
            )
        )

        log.info("Order created: id={}, userId={}, amount={}", order.id, order.userId, order.amount)
        return order
    }

    @Transactional
    fun handlePaymentEvent(event: PaymentEvent) {
        // 멱등성 체크: 이미 처리된 이벤트인지 확인
        if (processedEventRepository.existsById(event.eventId)) {
            log.info("Event already processed, skipping: eventId={}", event.eventId)
            return
        }

        val order = orderRepository.findById(event.orderId).orElseThrow {
            IllegalArgumentException("Order not found: ${event.orderId}")
        }

        when (event.eventType) {
            PaymentEventType.PAYMENT_COMPLETED -> {
                order.status = OrderStatus.PAID
                orderRepository.save(order)
                log.info("Order status updated to PAID: orderId={}", order.id)
            }
            PaymentEventType.PAYMENT_FAILED -> {
                order.status = OrderStatus.CANCELLED
                orderRepository.save(order)
                log.info("Order status updated to CANCELLED: orderId={}", order.id)
            }
        }

        // 처리 완료 기록
        processedEventRepository.save(
            ProcessedEvent(eventId = event.eventId, eventType = event.eventType.name)
        )
    }

    fun getOrder(orderId: Long): Order =
        orderRepository.findById(orderId).orElseThrow {
            IllegalArgumentException("Order not found: $orderId")
        }

    fun getOrdersByUserId(userId: Long): List<Order> =
        orderRepository.findByUserId(userId)
}
