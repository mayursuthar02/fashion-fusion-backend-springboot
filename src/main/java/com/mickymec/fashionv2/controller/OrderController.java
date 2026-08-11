package com.mickymec.fashionv2.controller;

import com.mickymec.fashionv2.dto.UpdateOrderStatusRequest;
import com.mickymec.fashionv2.repository.OrderRepository;
import com.mickymec.fashionv2.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/vendor-orders")
    public ResponseEntity<?> getVendorOrders() {
        return ResponseEntity.ok(
                orderService.getVendorOrders()
        );
    }

    @GetMapping("/get-orders")
    public ResponseEntity<?> getOrders() {
        return ResponseEntity.ok(
                orderService.getOrders()
        );
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderById(
            @PathVariable String orderId
    ) {
        return ResponseEntity.ok(
                orderService.getOrderById(orderId)
        );
    }

    @GetMapping("/sessionId/{sessionId}")
    public ResponseEntity<?> getOrdersBySessionId(
            @PathVariable String sessionId
    ) {
        return ResponseEntity.ok(
                orderService.getOrdersBySessionId(sessionId)
        );
    }


    @GetMapping("/vendor/{orderId}")
    public ResponseEntity<?> getVendorOrderById(
            @PathVariable String orderId
    ) {
        return ResponseEntity.ok(
                orderService.getVendorOrderById(orderId)
        );
    }

    @PutMapping("/update-status/{orderId}")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable String orderId,
            @RequestBody UpdateOrderStatusRequest request
    ) {

        return ResponseEntity.ok(
                orderService.updateOrderStatus(
                        orderId,
                        request
                )
        );
    }
}
