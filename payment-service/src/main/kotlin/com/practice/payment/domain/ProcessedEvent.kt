package com.practice.payment.domain

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "processed_event")
class ProcessedEvent(
    @Id
    val eventId: UUID,

    @Column(nullable = false)
    val eventType: String,

    @Column(nullable = false)
    val processedAt: LocalDateTime = LocalDateTime.now()
)
