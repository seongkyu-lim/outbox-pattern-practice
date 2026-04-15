package com.practice.order.controller

import com.practice.order.domain.Order
import com.practice.order.domain.OrderService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal

data class CreateOrderRequest(
    val userId: Long,
    val amount: BigDecimal
)

@RestController
@RequestMapping("/api/orders")
class OrderController(
    private val orderService: OrderService
) {
    @PostMapping
    fun createOrder(@RequestBody request: CreateOrderRequest): ResponseEntity<Order> {
        val order = orderService.createOrder(request.userId, request.amount)
        return ResponseEntity.ok(order)
    }
}
