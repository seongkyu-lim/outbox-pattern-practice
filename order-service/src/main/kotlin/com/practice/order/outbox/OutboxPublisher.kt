package com.practice.order.outbox

import com.practice.common.config.RabbitMQConstants
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class OutboxPublisher(
    private val outboxEventRepository: OutboxEventRepository,
    private val rabbitTemplate: RabbitTemplate
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(fixedDelay = 5000)
    @Transactional
    fun publishOutboxEvents() {
        val events = outboxEventRepository.findPendingEvents()

        if (events.isEmpty()) return

        log.info("Found {} pending outbox events to publish", events.size)

        for (event in events) {
            try {
                rabbitTemplate.convertAndSend(
                    RabbitMQConstants.ORDER_EXCHANGE,
                    RabbitMQConstants.ORDER_ROUTING_KEY,
                    event.payload
                )
                event.markAsSent()
                outboxEventRepository.save(event)
                log.info("Published outbox event: id={}, type={}, aggregateId={}",
                    event.id, event.eventType, event.aggregateId)
            } catch (e: Exception) {
                event.incrementRetry()
                outboxEventRepository.save(event)
                log.error("Failed to publish outbox event: id={}, retryCount={}/{}",
                    event.id, event.retryCount, OutboxEvent.MAX_RETRY_COUNT, e)
                if (!event.isRetryable()) {
                    log.error("Outbox event exhausted retries: id={}, type={}", event.id, event.eventType)
                }
            }
        }
    }
}
