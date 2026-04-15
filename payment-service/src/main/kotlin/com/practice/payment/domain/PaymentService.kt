package com.practice.payment.domain

import com.fasterxml.jackson.databind.ObjectMapper
import com.practice.common.event.OrderEvent
import com.practice.common.event.OrderEventType
import com.practice.common.event.PaymentEvent
import com.practice.common.event.PaymentEventType
import com.practice.payment.outbox.OutboxEvent
import com.practice.payment.outbox.OutboxEventRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
class PaymentService(
    private val paymentRepository: PaymentRepository,
    private val processedEventRepository: ProcessedEventRepository,
    private val outboxEventRepository: OutboxEventRepository,
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun processOrderEvent(event: OrderEvent) {
        // 멱등성 체크
        if (processedEventRepository.existsById(event.eventId)) {
            log.info("Event already processed, skipping: eventId={}", event.eventId)
            return
        }

        when (event.eventType) {
            OrderEventType.ORDER_CREATED -> processPayment(event)
            OrderEventType.ORDER_CANCELLED -> {
                log.info("Order cancelled, no payment needed: orderId={}", event.orderId)
            }
        }

        // 처리 완료 기록
        processedEventRepository.save(
            ProcessedEvent(eventId = event.eventId, eventType = event.eventType.name)
        )
    }

    private fun processPayment(event: OrderEvent) {
        // 결제 처리 (실제로는 PG사 연동 등이 필요하지만, 여기서는 항상 성공으로 처리)
        val payment = paymentRepository.save(
            Payment(
                orderId = event.orderId,
                userId = event.userId,
                amount = event.amount
            )
        )

        log.info("Payment completed: paymentId={}, orderId={}, amount={}",
            payment.id, payment.orderId, payment.amount)

        // 결제 결과를 Outbox에 저장 → order-service로 전달
        val paymentEvent = PaymentEvent(
            eventId = UUID.randomUUID(),
            eventType = PaymentEventType.PAYMENT_COMPLETED,
            paymentId = payment.id,
            orderId = payment.orderId,
            createdAt = LocalDateTime.now()
        )

        outboxEventRepository.save(
            OutboxEvent(
                aggregateType = "Payment",
                aggregateId = payment.id,
                eventType = PaymentEventType.PAYMENT_COMPLETED.name,
                payload = objectMapper.writeValueAsString(paymentEvent)
            )
        )
    }
}
