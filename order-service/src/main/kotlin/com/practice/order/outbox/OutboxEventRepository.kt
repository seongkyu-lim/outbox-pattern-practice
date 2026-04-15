package com.practice.order.outbox

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface OutboxEventRepository : JpaRepository<OutboxEvent, UUID> {
    fun findBySentFalseOrderByCreatedAtAsc(): List<OutboxEvent>
}
