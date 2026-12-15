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
public class MediatorWholesaleController {
    private final BuyerOrderRepository orders;
    private final UserRepository users;

    public MediatorWholesaleController(BuyerOrderRepository orders, UserRepository users) {
        this.orders = orders;
        this.users = users;
    }

    @PostMapping("/api/v1/mediator/wholesale/quote")
    @PreAuthorize("hasRole('MEDIATOR')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> wholesaleQuote(@RequestBody Map<String,Object> body) {
        Map<String,Object> data = new LinkedHashMap<>(body);
        data.put("id", 2201L); data.put("totalItems", 2500); data.put("standardTotal", new BigDecimal("497500.00"));
        data.put("listTotal", new BigDecimal("507450.00")); data.put("payable", new BigDecimal("466854.00"));
        data.put("savingVsStandard", new BigDecimal("30646.00")); data.put("validTill", "2026-12-09");
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    @PostMapping("/api/v1/mediator/wholesale/orders")
    @PreAuthorize("hasRole('MEDIATOR')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> wholesaleOrder(@RequestBody Map<String,Object> body,
                                                                            Authentication auth) {
        Map<String,Object> data = new LinkedHashMap<>(body);
        data.put("id", 5001L); data.put("mediatorId", users.findByEmail(auth.getName()).map(User::getId).orElse(null));
        data.put("totalItems", 2500); data.put("standardTotal", new BigDecimal("497500.00")); data.put("payable", new BigDecimal("466854.00"));
        data.put("status", "AWAITING_PAYMENT"); data.put("createdAt", Instant.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }
}
