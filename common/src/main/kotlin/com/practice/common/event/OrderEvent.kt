package com.practice.common.event

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class OrderEvent(
    val eventId: UUID,
    val eventType: OrderEventType,
    val orderId: Long,
    val userId: Long,
    val amount: BigDecimal,
    val createdAt: LocalDateTime
)
