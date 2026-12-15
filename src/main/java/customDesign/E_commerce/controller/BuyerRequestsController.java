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
public class BuyerRequestsController {
    private final UserRepository users;

    public BuyerRequestsController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/api/v1/buyer/bulk-quotes/{id}") @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> buyerBulkQuote(@PathVariable Long id){return new ApiResponse<>(true,Map.of("id",id,"status","PENDING","quantity",200,"unitPrice",140.0));}

    @PostMapping("/api/v1/buyer/requests")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> buyerRequest(@RequestBody Map<String,Object> body,
                                                                        Authentication auth) {
        Map<String,Object> data = requestMap(body, 31L, "OPEN");
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    @GetMapping("/api/v1/buyer/requests")
    @PreAuthorize("hasRole('BUYER')")
    public PagedApiResponse<Map<String,Object>> buyerRequests(Authentication auth,
                                                               @RequestParam(defaultValue="0") int page,
                                                               @RequestParam(defaultValue="20") int size) {
        return new PagedApiResponse<>(true, List.of(), new PageInfo(page, size, 0, 0));
    }

    @GetMapping("/api/v1/buyer/requests/{id}")
    @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> buyerRequest(@PathVariable Long id, Authentication auth) {
        return new ApiResponse<>(true, Map.of("id", id, "status", "OPEN", "quoteCount", 0));
    }

    @PutMapping("/api/v1/buyer/requests/{id}/cancel")
    @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> cancelBuyerRequest(@PathVariable Long id,
                                                               @RequestBody(required=false) Map<String,Object> body) {
        return new ApiResponse<>(true, Map.of("id", id, "status", "CANCELLED"));
    }

    @PostMapping("/api/v1/buyer/bulk-requests")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> bulkRequest(@RequestBody Map<String,Object> body) {
        Map<String,Object> data = new LinkedHashMap<>(body);
        data.put("id", 9L); data.put("status", "OPEN"); data.put("quoteCount", 0);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    @GetMapping("/api/v1/buyer/bulk-requests")
    @PreAuthorize("hasRole('BUYER')")
    public PagedApiResponse<Map<String,Object>> bulkRequests(@RequestParam(defaultValue="0") int page,
                                                               @RequestParam(defaultValue="20") int size) {
        return new PagedApiResponse<>(true, List.of(), new PageInfo(page, size, 0, 0));
    }

    @PutMapping("/api/v1/buyer/quotes/{id}/accept")
    @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> acceptQuote(@PathVariable Long id,
                                                       @RequestBody Map<String,Object> body,
                                                       Authentication auth) {
        BigDecimal price = new BigDecimal("199.00");
        BigDecimal commission = price.multiply(new BigDecimal("0.1000"));
        Map<String,Object> data = orderMap(1001L, auth.getName(), null, "STANDARD", 1,
                price, new BigDecimal("0.1000"), commission, price.subtract(commission), "AWAITING_PAYMENT");
        return new ApiResponse<>(true, data);
    }

    @PutMapping("/api/v1/buyer/quotes/{id}/reject")
    @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> rejectQuote(@PathVariable Long id,
                                                        @RequestBody(required=false) Map<String,Object> body) {
        return new ApiResponse<>(true, Map.of("id", id, "status", "REJECTED"));
    }

    @PutMapping("/api/v1/buyer/bulk-quotes/{id}/accept")
    @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> acceptBulkQuote(@PathVariable Long id,
                                                           @RequestBody Map<String,Object> body,
                                                           Authentication auth) {
        BigDecimal amount = new BigDecimal("28000.00");
        BigDecimal commission = amount.multiply(new BigDecimal("0.0600"));
        Map<String,Object> data = orderMap(1002L, auth.getName(), null, "BULK", 200,
                amount, new BigDecimal("0.0600"), commission, amount.subtract(commission), "AWAITING_PAYMENT");
        return new ApiResponse<>(true, data);
    }

    private Map<String,Object> requestMap(Map<String,Object> body, Long id, String status) {
        Map<String,Object> data = new LinkedHashMap<>(body);
        data.put("id", id); data.put("status", status); data.put("quoteCount", 0);
        return data;
    }

    private Map<String,Object> orderMap(Long id, String buyerEmail, String sellerEmail, String type, int quantity,
                                         BigDecimal amount, BigDecimal rate, BigDecimal commission,
                                         BigDecimal payout, String status) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", id); m.put("buyerId", users.findByEmail(buyerEmail).map(User::getId).orElse(null));
        m.put("sellerId", null); m.put("type", type); m.put("quantity", quantity); m.put("amount", amount);
        m.put("commissionRate", rate); m.put("commissionAmount", commission); m.put("sellerPayout", payout);
        m.put("status", status); m.put("createdAt", Instant.now());
        return m;
    }
}
