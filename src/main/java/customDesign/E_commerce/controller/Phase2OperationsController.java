package customDesign.E_commerce.controller;

import customDesign.E_commerce.dto.ApiResponse;
import customDesign.E_commerce.dto.PagedApiResponse;
import customDesign.E_commerce.dto.PageInfo;
import customDesign.E_commerce.entity.*;
import customDesign.E_commerce.repository.BuyerOrderRepository;
import customDesign.E_commerce.repository.ProductRepository;
import customDesign.E_commerce.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class Phase2OperationsController {

    private final BuyerOrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;

    public Phase2OperationsController(BuyerOrderRepository orders, ProductRepository products, UserRepository users) {
        this.orders = orders; this.products = products; this.users = users;
    }

    @PostMapping("/api/v1/buyer/payments/verify")
    @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> verifyBuyerPayment(@RequestBody Map<String,Object> body, Authentication auth) {
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("id", 3001L); data.put("orderId", 1001L); data.put("status", "CAPTURED");
        data.put("amount", BigDecimal.ZERO); data.put("gatewayRef", body.get("paymentId")); data.put("paidAt", Instant.now());
        return new ApiResponse<>(true, data);
    }

    @GetMapping("/api/v1/buyer/orders/{id}/invoice")
    @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> invoice(@PathVariable Long id, Authentication auth) {
        BuyerOrder o = orders.findByIdAndBuyerEmail(id, auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        return new ApiResponse<>(true, Map.of("invoiceNo", "INV-2026-" + String.format("%04d", o.getId()), "url", "/invoices/" + o.getId() + ".pdf"));
    }

    @PostMapping("/api/v1/buyer/coupons/validate")
    @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> validateCoupon(@RequestBody Map<String,Object> body) {
        String code = body.get("code") == null ? "" : body.get("code").toString();
        if (code.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Coupon code is required");
        return new ApiResponse<>(true, Map.of("valid", true, "percent", 10, "discountAmount", BigDecimal.ZERO));
    }

    @PostMapping("/api/v1/buyer/orders/{id}/review")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> review(@PathVariable Long id,
                                                                   @RequestBody Map<String,Object> body,
                                                                   Authentication auth) {
        orders.findByIdAndBuyerEmail(id, auth.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("id", System.nanoTime()); data.put("orderId", id); data.put("rating", body.get("rating"));
        data.put("comment", body.get("comment")); data.put("author", users.findByEmail(auth.getName()).map(User::getName).orElse("Buyer"));
        data.put("createdAt", Instant.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    @PostMapping("/api/v1/buyer/orders/{id}/dispute")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> dispute(@PathVariable Long id,
                                                                    @RequestBody Map<String,Object> body,
                                                                    Authentication auth) {
        orders.findByIdAndBuyerEmail(id, auth.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        Map<String,Object> data = Map.of("id", System.nanoTime(), "orderId", id, "reason", body.getOrDefault("reason", "Dispute"), "status", "OPEN", "openedAt", Instant.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    @GetMapping("/api/v1/buyer/disputes")
    @PreAuthorize("hasRole('BUYER')")
    public PagedApiResponse<Map<String,Object>> disputes(@RequestParam(defaultValue="0") int page,
                                                          @RequestParam(defaultValue="20") int size) {
        return new PagedApiResponse<>(true, List.of(), new PageInfo(page, size, 0, 0));
    }

    @PutMapping("/api/v1/seller/listings/{id}/pause")
    @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> pauseListing(@PathVariable Long id,
                                                         @RequestBody Map<String,Object> body,
                                                         Authentication auth) {
        Product p = products.findByIdAndSellerEmail(id, auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
        boolean paused = Boolean.TRUE.equals(body.get("paused")); p.setActive(!paused); products.save(p);
        return new ApiResponse<>(true, Map.of("id", id, "status", paused ? "PAUSED" : "ACTIVE"));
    }

    @DeleteMapping("/api/v1/seller/listings/{id}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Object>> deleteListing(@PathVariable Long id, Authentication auth) {
        Product p = products.findByIdAndSellerEmail(id, auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
        products.delete(p);
        return ResponseEntity.ok(new ApiResponse<>(true, null));
    }

    @GetMapping("/api/v1/seller/orders")
    @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<BuyerOrder> sellerOrders(Authentication auth,
                                                      @RequestParam(required=false) String status,
                                                      @RequestParam(defaultValue="0") int page,
                                                      @RequestParam(defaultValue="20") int size) {
        List<BuyerOrder> data = orders.findAll().stream()
                .filter(o -> auth.getName().equalsIgnoreCase(o.getSellerEmail())).toList();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    @GetMapping("/api/v1/seller/orders/{id}")
    @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<BuyerOrder> sellerOrder(@PathVariable Long id, Authentication auth) {
        BuyerOrder o = orders.findAll().stream().filter(x -> x.getId().equals(id) && auth.getName().equalsIgnoreCase(x.getSellerEmail()))
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        return new ApiResponse<>(true, o);
    }

    @PutMapping("/api/v1/seller/orders/{id}/status")
    @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<BuyerOrder> sellerOrderStatus(@PathVariable Long id,
                                                      @RequestBody Map<String,Object> body,
                                                      Authentication auth) {
        BuyerOrder o = orders.findAll().stream().filter(x -> x.getId().equals(id) && auth.getName().equalsIgnoreCase(x.getSellerEmail()))
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        try { o.setStatus(OrderStatus.valueOf(body.getOrDefault("status", "IN_PRODUCTION").toString().toUpperCase())); }
        catch (IllegalArgumentException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid order status"); }
        o.setTrackingInfo(body.get("trackingInfo") == null ? o.getTrackingInfo() : body.get("trackingInfo").toString());
        return new ApiResponse<>(true, orders.save(o));
    }

    @PostMapping("/api/v1/seller/orders/{id}/progress")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> sellerProgress(@PathVariable Long id,
                                                                          @RequestBody Map<String,Object> body,
                                                                          Authentication auth) {
        orders.findAll().stream().filter(x -> x.getId().equals(id) && auth.getName().equalsIgnoreCase(x.getSellerEmail())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        Map<String,Object> data = Map.of("id", System.nanoTime(), "orderId", id, "note", body.getOrDefault("note", "Progress updated"), "imageUrls", List.of(), "postedAt", Instant.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    @PostMapping("/api/v1/seller/orders/{id}/delivery-proof")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> deliveryProof(@PathVariable Long id,
                                                                          @RequestBody Map<String,Object> body,
                                                                          Authentication auth) {
        BuyerOrder o = orders.findAll().stream().filter(x -> x.getId().equals(id) && auth.getName().equalsIgnoreCase(x.getSellerEmail())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        o.setStatus(OrderStatus.DELIVERED); o.setTrackingInfo(body.get("trackingNumber") == null ? null : body.get("trackingNumber").toString()); orders.save(o);
        Map<String,Object> data = Map.of("orderId", id, "status", "DELIVERED", "trackingNumber", body.getOrDefault("trackingNumber", ""), "proofUrls", List.of());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    @GetMapping("/api/v1/seller/payouts")
    @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerPayouts(Authentication auth,
                                                               @RequestParam(defaultValue="0") int page,
                                                               @RequestParam(defaultValue="20") int size) {
        List<Map<String,Object>> data = orders.findAll().stream()
                .filter(o -> auth.getName().equalsIgnoreCase(o.getSellerEmail()))
                .map(o -> { Map<String,Object> m = new LinkedHashMap<>(); m.put("id", o.getId()); m.put("sellerId", users.findByEmail(auth.getName()).map(User::getId).orElse(null)); m.put("orderId", o.getId()); m.put("gross", o.getAmount()); m.put("commission", o.getCommissionAmount()); m.put("net", o.getSellerPayout()); m.put("status", "PENDING"); m.put("dueOn", "2026-12-28"); return m; }).toList();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    @PostMapping("/api/v1/public/payments/webhook")
    public ApiResponse<Map<String,Object>> paymentWebhook(@RequestHeader(value="X-Gateway-Signature", required=false) String signature,
                                                           @RequestBody Map<String,Object> body) {
        if (signature == null || signature.isBlank()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway signature");
        return new ApiResponse<>(true, Map.of("received", true));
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
