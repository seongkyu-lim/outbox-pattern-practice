package com.practice.order.controller

import com.practice.order.domain.Order
import com.practice.order.domain.OrderService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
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

    @GetMapping("/{orderId}")
    fun getOrder(@PathVariable orderId: Long): ResponseEntity<Order> {
        val order = orderService.getOrder(orderId)
        return ResponseEntity.ok(order)
    }

    @GetMapping
    fun getOrdersByUserId(@RequestParam userId: Long): ResponseEntity<List<Order>> {
        val orders = orderService.getOrdersByUserId(userId)
        return ResponseEntity.ok(orders)
    }
}
