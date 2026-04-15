package com.practice.common.event

import java.time.LocalDateTime
import java.util.UUID

data class PaymentEvent(
    val eventId: UUID,
    val eventType: PaymentEventType,
    val paymentId: Long,
    val orderId: Long,
    val createdAt: LocalDateTime
)

enum class PaymentEventType {
    PAYMENT_COMPLETED,
    PAYMENT_FAILED
}
