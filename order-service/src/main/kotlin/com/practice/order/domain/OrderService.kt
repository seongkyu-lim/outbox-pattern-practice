package com.practice.order.domain

import com.fasterxml.jackson.databind.ObjectMapper
import com.practice.common.event.OrderEvent
import com.practice.common.event.OrderEventType
import com.practice.order.outbox.OutboxEvent
import com.practice.order.outbox.OutboxEventRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val outboxEventRepository: OutboxEventRepository,
    private val objectMapper: ObjectMapper
) {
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

        return order
    }
}
