package com.practice.payment.outbox

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.util.UUID

interface OutboxEventRepository : JpaRepository<OutboxEvent, UUID> {

    @Query("SELECT e FROM OutboxEvent e WHERE e.sent = false AND e.retryCount < :maxRetry ORDER BY e.createdAt ASC")
    fun findPendingEvents(maxRetry: Int = OutboxEvent.MAX_RETRY_COUNT): List<OutboxEvent>
}
