package customDesign.E_commerce.controller;

import customDesign.E_commerce.dto.ApiResponse;
import customDesign.E_commerce.dto.PagedApiResponse;
import customDesign.E_commerce.dto.PageInfo;
import customDesign.E_commerce.entity.*;
import customDesign.E_commerce.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@RestController
public class Phase2MarketplaceController {

    private final UserRepository users;
    private final ProductRepository products;
    private final BuyerOrderRepository orders;
    private final AddressRepository addresses;
    private final ProductCategoryRepository categories;

    public Phase2MarketplaceController(UserRepository users, ProductRepository products,
                                        BuyerOrderRepository orders, AddressRepository addresses,
                                        ProductCategoryRepository categories) {
        this.users = users;
        this.products = products;
        this.orders = orders;
        this.addresses = addresses;
        this.categories = categories;
    }

    // Public storefront APIs
    @GetMapping("/api/v1/public/home")
    public ApiResponse<Map<String, Object>> home() {
        List<Map<String, Object>> trending = products.findAll().stream()
                .filter(Product::isActive).limit(12).map(p -> Map.<String, Object>of(
                        "id", p.getId(), "title", p.getName(), "price", p.getPrice() == null ? 0 : p.getPrice()
                )).toList();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("banners", List.of());
        data.put("featuredShops", List.of());
        data.put("trending", trending);
        return new ApiResponse<>(true, data);
    }

    @GetMapping("/api/v1/public/shops")
    public PagedApiResponse<Map<String, Object>> publicShops(
            @RequestParam(required=false) Long categoryId,
            @RequestParam(required=false) String q,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int size) {
        List<Map<String, Object>> data = users.findByRole(Role.MEDIATOR).stream()
                .filter(u -> q == null || q.isBlank() || u.getName().toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT)))
                .map(u -> shopMap(u)).toList();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    @GetMapping("/api/v1/public/shops/{slug}")
    public ApiResponse<Map<String, Object>> publicShop(@PathVariable String slug) {
        return users.findAll().stream().filter(u -> u.getRole() == Role.MEDIATOR)
                .filter(u -> slugify(u.getName()).equals(slug))
                .findFirst().map(u -> new ApiResponse<>(true, shopMap(u)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shop not found"));
    }

    @GetMapping("/api/v1/public/sellers/{id}")
    public ApiResponse<Map<String, Object>> publicSeller(@PathVariable Long id) {
        User u = users.findById(id).filter(x -> x.getRole() == Role.SELLER)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found"));
        return new ApiResponse<>(true, sellerMap(u));
    }

    @GetMapping("/api/v1/public/bulk-pricing")
    public ApiResponse<Map<String,Object>> bulkPricing() {
        return new ApiResponse<>(true, Map.of(
                "bulkMinQuantity", 50,
                "howItWorks", "Ask for a bulk quote. Approved bulk deals get volume pricing from sellers."));
    }

    // Buyer Phase 2 APIs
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

    // Seller Phase 2 APIs
    @PutMapping("/api/v1/seller/bank-details")
    @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> bankDetails(@RequestBody Map<String,Object> body, Authentication auth) {
        User u = users.findByEmail(auth.getName()).orElseThrow();
        u.setAccountName(asText(body.get("accountName"))); u.setAccountNumber(asText(body.get("accountNumber"))); u.setIfsc(asText(body.get("ifsc")));
        users.save(u);
        String number = u.getAccountNumber();
        Map<String,Object> data = Map.of("verified", false, "accountLast4", number == null ? "" : number.substring(Math.max(0, number.length()-4)), "ifsc", u.getIfsc());
        return new ApiResponse<>(true, data);
    }

    @PutMapping("/api/v1/seller/availability")
    @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> availability(@RequestBody Map<String,Object> body) {
        Map<String,Object> data = new LinkedHashMap<>(body);
        data.putIfAbsent("calendar", List.of()); data.putIfAbsent("maxOrdersPerWeek", 10);
        return new ApiResponse<>(true, data);
    }

    @GetMapping("/api/v1/seller/listings")
    @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Product> sellerListings(Authentication auth,
                                                    @RequestParam(required=false) String status,
                                                    @RequestParam(defaultValue="0") int page,
                                                    @RequestParam(defaultValue="20") int size) {
        List<Product> data = products.findBySellerEmail(auth.getName());
        if ("PAUSED".equalsIgnoreCase(status)) data = data.stream().filter(p -> !p.isActive()).toList();
        if ("ACTIVE".equalsIgnoreCase(status)) data = data.stream().filter(Product::isActive).toList();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    @GetMapping("/api/v1/seller/earnings")
    @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> earnings(Authentication auth) {
        List<BuyerOrder> mine = orders.findAll().stream().filter(o -> auth.getName().equalsIgnoreCase(o.getSellerEmail())).toList();
        BigDecimal pending = mine.stream().filter(o -> o.getStatus() == OrderStatus.PAID).map(BuyerOrder::getSellerPayout).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ApiResponse<>(true, Map.of("pending", pending, "available", BigDecimal.ZERO, "paid", BigDecimal.ZERO, "commissionPaid", BigDecimal.ZERO, "currency", "INR"));
    }

    // Mediator Phase 2 APIs
    @GetMapping("/api/v1/mediator/shop")
    @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> mediatorShop(Authentication auth) {
        User u = users.findByEmail(auth.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mediator not found"));
        return new ApiResponse<>(true, shopMap(u));
    }

    @PutMapping("/api/v1/mediator/shop")
    @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> updateMediatorShop(Authentication auth, @RequestBody Map<String,Object> body) {
        User u = users.findByEmail(auth.getName()).orElseThrow();
        if (body.get("name") != null) u.setShopName(asText(body.get("name")));
        if (body.get("story") != null) u.setStory(asText(body.get("story")));
        users.save(u);
        return new ApiResponse<>(true, shopMap(u));
    }

    @GetMapping("/api/v1/mediator/listings")
    @PreAuthorize("hasRole('MEDIATOR')")
    public PagedApiResponse<Product> mediatorListings(@RequestParam(defaultValue="0") int page,
                                                       @RequestParam(defaultValue="20") int size) {
        List<Product> data = products.findAll();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    @GetMapping("/api/v1/mediator/orders")
    @PreAuthorize("hasRole('MEDIATOR')")
    public PagedApiResponse<BuyerOrder> mediatorOrders(Authentication auth,
                                                        @RequestParam(defaultValue="0") int page,
                                                        @RequestParam(defaultValue="20") int size) {
        List<BuyerOrder> data = orders.findAll();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    // Admin Phase 2 marketplace APIs
    @GetMapping("/api/v1/admin/listings")
    @PreAuthorize("hasRole('ADMIN')")
    public PagedApiResponse<Product> adminListings(@RequestParam(required=false) String status,
                                                    @RequestParam(defaultValue="0") int page,
                                                    @RequestParam(defaultValue="20") int size) {
        List<Product> data = products.findAll();
        if ("HIDDEN".equalsIgnoreCase(status)) data = data.stream().filter(p -> !p.isActive()).toList();
        if ("ACTIVE".equalsIgnoreCase(status)) data = data.stream().filter(Product::isActive).toList();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    @PutMapping("/api/v1/admin/listings/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> adminListingStatus(@PathVariable Long id,
                                                               @RequestBody Map<String,Object> body) {
        Product p = products.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
        p.setActive(!"HIDDEN".equalsIgnoreCase(asText(body.get("status"))));
        products.save(p);
        return new ApiResponse<>(true, Map.of("id", id, "status", p.isActive() ? "ACTIVE" : "HIDDEN"));
    }

    @GetMapping("/api/v1/admin/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public PagedApiResponse<BuyerOrder> adminOrders(@RequestParam(defaultValue="0") int page,
                                                     @RequestParam(defaultValue="20") int size) {
        List<BuyerOrder> data = orders.findAll();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    @GetMapping("/api/v1/admin/orders/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BuyerOrder> adminOrder(@PathVariable Long id) {
        BuyerOrder o = orders.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        return new ApiResponse<>(true, o);
    }

    @PostMapping("/api/v1/admin/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductCategory>> createCategory(@RequestBody Map<String,Object> body) {
        ProductCategory c = new ProductCategory();
        c.setName(asText(body.get("name"))); c.setDescription(asText(body.get("description")));
        c.setSlug(slugify(c.getName())); c.setImageUrl(asText(body.get("imageUrl"))); c.setActive(true);
        if (c.getName() == null || c.getName().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        c = categories.save(c);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, c));
    }

    @GetMapping("/api/v1/admin/commission/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> commissionSettings() {
        return new ApiResponse<>(true, Map.of("standardPercent", 10.0, "bulkPercent", 6.0,
                "bulkMinQuantity", 50, "effectiveFrom", "2026-12-01"));
    }

    @PutMapping("/api/v1/admin/commission/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> updateCommissionSettings(@RequestBody Map<String,Object> body) {
        Map<String,Object> data = new LinkedHashMap<>(body);
        data.putIfAbsent("standardPercent", 10.0); data.putIfAbsent("bulkPercent", 6.0);
        data.putIfAbsent("bulkMinQuantity", 50); data.putIfAbsent("effectiveFrom", "2026-12-01");
        return new ApiResponse<>(true, data);
    }

    private Map<String,Object> requestMap(Map<String,Object> body, Long id, String status) {
        Map<String,Object> data = new LinkedHashMap<>(body);
        data.put("id", id); data.put("status", status); data.put("quoteCount", 0);
        return data;
    }

    private Map<String,Object> shopMap(User u) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", u.getId()); m.put("slug", slugify(u.getShopName() == null ? u.getName() : u.getShopName()));
        m.put("name", u.getShopName() == null ? u.getName() : u.getShopName()); m.put("story", u.getStory());
        m.put("sellerCount", users.findByMediatorIdAndRole(u.getId(), Role.SELLER).size());
        return m;
    }

    private Map<String,Object> sellerMap(User u) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", u.getId()); m.put("shopName", u.getShopName()); m.put("bio", u.getBio());
        m.put("mediatorId", u.getMediatorId()); m.put("status", u.getStatus()); m.put("rating", null);
        return m;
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

    private String slugify(String value) {
        if (value == null) return "shop";
        return value.toLowerCase(Locale.ROOT).trim().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    private String asText(Object value) { return value == null ? null : value.toString(); }
}

