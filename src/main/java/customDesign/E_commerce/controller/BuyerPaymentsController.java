package customDesign.E_commerce.controller;

import customDesign.E_commerce.dto.*;
import customDesign.E_commerce.entity.*;
import customDesign.E_commerce.repository.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.*;
import java.time.*;
import java.util.*;

@RestController
public class BuyerPaymentsController {
    private final BuyerOrderRepository orders;

    public BuyerPaymentsController(BuyerOrderRepository orders) {
        this.orders = orders;
    }

    @PostMapping("/api/v1/buyer/payments/verify")
    @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> verifyBuyerPayment(@RequestBody Map<String,Object> body, Authentication auth) {
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("id", 3001L); data.put("orderId", 1001L); data.put("status", "CAPTURED");
        data.put("amount", BigDecimal.ZERO); data.put("gatewayRef", body.get("paymentId")); data.put("paidAt", Instant.now());
        return new ApiResponse<>(true, data);
    }

    @PostMapping("/api/v1/buyer/payments")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> startPayment(@RequestBody Map<String,Object> body,
                                                                        Authentication auth) {
        Object orderId = body.get("orderId");
        BuyerOrder order = orders.findById(orderId == null ? -1L : Long.valueOf(orderId.toString()))
                .filter(o -> o.getBuyerEmail().equalsIgnoreCase(auth.getName()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("orderId", order.getId()); data.put("gatewayOrderId", "order_local_" + order.getId());
        data.put("amount", order.getAmount()); data.put("currency", "INR"); data.put("gatewayKey", "rzp_test_local");
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }
}
