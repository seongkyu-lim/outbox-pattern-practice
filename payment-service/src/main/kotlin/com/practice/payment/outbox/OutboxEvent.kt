package com.practice.payment.outbox

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "outbox_event")
class OutboxEvent(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val aggregateType: String,

    @Column(nullable = false)
    val aggregateId: Long,

    @Column(nullable = false)
    val eventType: String,

    @Column(nullable = false, columnDefinition = "TEXT")
    val payload: String,

    @Column(nullable = false)
    var sent: Boolean = false,

    @Column(nullable = false)
    var retryCount: Int = 0,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    var sentAt: LocalDateTime? = null
) {
    companion object {
        const val MAX_RETRY_COUNT = 5
    }

    fun markAsSent() {
        this.sent = true
        this.sentAt = LocalDateTime.now()
    }

    fun incrementRetry() {
        this.retryCount++
    }

    fun isRetryable(): Boolean = retryCount < MAX_RETRY_COUNT
}
