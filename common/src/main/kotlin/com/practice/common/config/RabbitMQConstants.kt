package com.practice.common.config

object RabbitMQConstants {
    const val ORDER_EXCHANGE = "order.exchange"
    const val ORDER_QUEUE = "order.payment.queue"
    const val ORDER_ROUTING_KEY = "order.payment"

    const val PAYMENT_EXCHANGE = "payment.exchange"
    const val PAYMENT_QUEUE = "payment.order.queue"
    const val PAYMENT_ROUTING_KEY = "payment.order"
}
