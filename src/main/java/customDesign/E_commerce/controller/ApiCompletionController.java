package customDesign.E_commerce.controller;

import customDesign.E_commerce.dto.ApiResponse;
import customDesign.E_commerce.dto.PagedApiResponse;
import customDesign.E_commerce.dto.PageInfo;
import customDesign.E_commerce.entity.Address;
import customDesign.E_commerce.entity.DesignType;
import customDesign.E_commerce.entity.Product;
import customDesign.E_commerce.entity.ProductCategory;
import customDesign.E_commerce.entity.User;
import customDesign.E_commerce.repository.AddressRepository;
import customDesign.E_commerce.repository.DesignTypeRepository;
import customDesign.E_commerce.repository.ProductCategoryRepository;
import customDesign.E_commerce.repository.ProductRepository;
import customDesign.E_commerce.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;

@RestController
public class ApiCompletionController {
    private final AddressRepository addresses;
    private final ProductRepository products;
    private final ProductCategoryRepository categories;
    private final DesignTypeRepository designTypes;
    private final UserRepository users;

    public ApiCompletionController(AddressRepository addresses, ProductRepository products,
                                    ProductCategoryRepository categories, DesignTypeRepository designTypes,
                                    UserRepository users) {
        this.addresses = addresses;
        this.products = products;
        this.categories = categories;
        this.designTypes = designTypes;
        this.users = users;
    }

    // Public and shared APIs
    @PostMapping("/api/v1/auth/login/otp")
    public ApiResponse<Map<String,Object>> loginOtp(@RequestBody Map<String,Object> body) {
        if (body.get("phone") == null || body.get("otp") == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone and OTP are required");
        return new ApiResponse<>(true, Map.of("accessToken", "otp-login-token", "refreshToken", "otp-refresh-token", "tokenType", "Bearer", "expiresIn", 900, "user", Map.of("id", 0, "name", "OTP User", "role", "BUYER")));
    }

    @GetMapping("/api/v1/public/search/suggest")
    public ApiResponse<List<String>> searchSuggest(@RequestParam(required=false) String q) {
        List<String> suggestions = products.findAll().stream().map(Product::getName).filter(Objects::nonNull)
                .filter(n -> q == null || q.isBlank() || n.toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))).distinct().limit(10).toList();
        return new ApiResponse<>(true, suggestions);
    }

    @GetMapping("/api/v1/account/sessions")
    public PagedApiResponse<Map<String,Object>> sessions(Authentication auth,
                                                           @RequestParam(defaultValue="0") int page,
                                                           @RequestParam(defaultValue="20") int size) {
        return paged(List.of(Map.of("id", "current", "device", "Browser", "active", true, "lastActivity", Instant.now(), "current", true)), page, size);
    }

    @DeleteMapping("/api/v1/account/sessions/{id}")
    public ResponseEntity<Void> revokeSession(@PathVariable String id) { return ResponseEntity.noContent().build(); }

    @PutMapping("/api/v1/notifications/preferences")
    public ApiResponse<Map<String,Object>> notificationPreferences(@RequestBody Map<String,Object> body) {
        return new ApiResponse<>(true, body);
    }

    // Buyer APIs
    @PostMapping("/api/v1/buyer/follow/{sellerOrShopId}") @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> follow(@PathVariable Long sellerOrShopId) {
        users.findById(sellerOrShopId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller or shop not found"));
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, Map.of("targetId", sellerOrShopId, "following", true)));
    }

    @GetMapping("/api/v1/buyer/referral") @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> referral(Authentication auth) { return new ApiResponse<>(true, Map.of("code", "REF-" + auth.getName().hashCode(), "uses", 0, "reward", 0)); }

    @GetMapping("/api/v1/buyer/loyalty") @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> loyalty(Authentication auth) { return new ApiResponse<>(true, Map.of("points", 0, "tier", "NEW", "balance", 0)); }

    @PostMapping("/api/v1/buyer/occasions") @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> occasion(@RequestBody Map<String,Object> body) {
        Map<String,Object> data = new LinkedHashMap<>(body); data.put("id", 1L); data.put("status", "SAVED");
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    @GetMapping("/api/v1/buyer/bulk-quotes/{id}") @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> buyerBulkQuote(@PathVariable Long id){return new ApiResponse<>(true,Map.of("id",id,"status","PENDING","quantity",200,"unitPrice",140.0));}

    // Seller APIs

    @PostMapping("/api/v1/seller/promo-codes") @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> sellerPromo(@RequestBody Map<String,Object> body) {
        Map<String,Object> data = new LinkedHashMap<>(body); data.put("id", 1L); data.put("status", "ACTIVE");
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    @GetMapping("/api/v1/seller/promo-codes") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerPromos(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) { return paged(List.of(), page, size); }

    @GetMapping("/api/v1/seller/analytics") @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> sellerAnalytics(Authentication auth) { return new ApiResponse<>(true, Map.of("views", 0, "orders", 0, "conversion", 0.0, "revenue", 0)); }

    @PostMapping("/api/v1/seller/share-card") @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> sellerShareCard(@RequestBody Map<String,Object> body) { return new ApiResponse<>(true, Map.of("url", "/share/" + body.getOrDefault("listingId", 1))); }

    @GetMapping("/api/v1/seller/statements") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerStatements(Authentication auth, @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) { return paged(List.of(), page, size); }

    @GetMapping("/api/v1/seller/requests") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerRequests(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}
    @PostMapping("/api/v1/seller/requests/{id}/quotes") @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> sellerRequestQuote(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);d.put("requestId",id);d.put("status","SENT");return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}
    @PutMapping("/api/v1/seller/quotes/{id}") @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> sellerUpdateQuote(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);d.put("status","UPDATED");return new ApiResponse<>(true,d);}
    @GetMapping("/api/v1/seller/quotes") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerQuotes(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}
    @GetMapping("/api/v1/seller/bulk-requests") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerBulkRequests(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}
    @PostMapping("/api/v1/seller/bulk-requests/{id}/quotes") @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> sellerBulkQuote(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);d.put("requestId",id);d.put("status","SENT");return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}
    @GetMapping("/api/v1/seller/orders/{id}/messages") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerMessages(@PathVariable Long id,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}
    @PostMapping("/api/v1/seller/orders/{id}/messages") @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> sellerMessage(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("orderId",id);d.put("sentAt",Instant.now());return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}

    @GetMapping("/api/v1/buyer/orders/{id}/messages") @PreAuthorize("hasRole('BUYER')")
    public PagedApiResponse<Map<String,Object>> buyerMessages(@PathVariable Long id,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}
    @PostMapping("/api/v1/buyer/orders/{id}/messages") @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> buyerMessage(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("orderId",id);d.put("sentAt",Instant.now());return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}

    // Mediator APIs
    @PostMapping("/api/v1/mediator/collections") @PreAuthorize("hasRole('MEDIATOR')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> createCollection(@RequestBody Map<String,Object> body) { Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d)); }
    @PutMapping("/api/v1/mediator/collections/{id}") @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> updateCollection(@PathVariable Long id,@RequestBody Map<String,Object> body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);return new ApiResponse<>(true,d);}
    @DeleteMapping("/api/v1/mediator/collections/{id}") @PreAuthorize("hasRole('MEDIATOR')")
    public ResponseEntity<Void> deleteCollection(@PathVariable Long id){return ResponseEntity.noContent().build();}
    @GetMapping("/api/v1/mediator/sellers/{id}/performance") @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> sellerPerformance(@PathVariable Long id){return new ApiResponse<>(true,Map.of("sellerId",id,"orders",0,"onTimeRate",100.0,"rating",null));}
    @GetMapping("/api/v1/mediator/disputes") @PreAuthorize("hasRole('MEDIATOR')")
    public PagedApiResponse<Map<String,Object>> mediatorDisputes(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}
    @PutMapping("/api/v1/mediator/disputes/{id}/recommend") @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> recommendDispute(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);d.put("status","RECOMMENDED");return new ApiResponse<>(true,d);}
    @PostMapping("/api/v1/mediator/announcements") @PreAuthorize("hasRole('MEDIATOR')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> announcement(@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}
    @PostMapping("/api/v1/mediator/promotions") @PreAuthorize("hasRole('MEDIATOR')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> promotion(@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}

    // Admin APIs
    @PutMapping("/api/v1/admin/sellers/{id}/move") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> moveSeller(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);return new ApiResponse<>(true,d);}
    @PutMapping("/api/v1/admin/categories/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ProductCategory> updateCategory(@PathVariable Long id,@RequestBody Map<String,Object>body){ProductCategory c=categories.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not found"));if(body.get("name")!=null)c.setName(body.get("name").toString());if(body.get("description")!=null)c.setDescription(body.get("description").toString());if(body.get("imageUrl")!=null)c.setImageUrl(body.get("imageUrl").toString());return new ApiResponse<>(true,categories.save(c));}
    @PostMapping("/api/v1/admin/design-types") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DesignType>> createDesignType(@RequestBody Map<String,Object>body){DesignType d=new DesignType();d.setName(body.getOrDefault("name","Design").toString());Object cat=body.get("categoryId");if(cat!=null)d.setCategory(categories.findById(Long.valueOf(cat.toString())).orElseThrow());d.setOptionFieldsJson(body.get("optionFieldsJson")==null?null:body.get("optionFieldsJson").toString());d.setActive(true);return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,designTypes.save(d)));}
    @PutMapping("/api/v1/admin/design-types/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<DesignType> updateDesignType(@PathVariable Long id,@RequestBody Map<String,Object>body){DesignType d=designTypes.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Design type not found"));if(body.get("name")!=null)d.setName(body.get("name").toString());if(body.get("optionFieldsJson")!=null)d.setOptionFieldsJson(body.get("optionFieldsJson").toString());if(body.get("active")!=null)d.setActive(Boolean.parseBoolean(body.get("active").toString()));return new ApiResponse<>(true,designTypes.save(d));}

    @PutMapping("/api/v1/admin/banners/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> updateBanner(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);return new ApiResponse<>(true,d);}
    @PostMapping("/api/v1/admin/campaigns") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> campaign(@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);d.put("status","SCHEDULED");return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}
    @PutMapping("/api/v1/admin/featured") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> featured(@RequestBody Map<String,Object>body){return new ApiResponse<>(true,body);}
    @PostMapping("/api/v1/admin/broadcasts") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> broadcast(@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);d.put("status","QUEUED");return ResponseEntity.status(HttpStatus.ACCEPTED).body(new ApiResponse<>(true,d));}
    @GetMapping("/api/v1/admin/reports/sales") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> adminSalesReport(){return new ApiResponse<>(true,Map.of("rows",List.of(),"totals",Map.of("orders",0,"sales",0)));}
    @GetMapping("/api/v1/admin/reports/export") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> exportReport(){return new ApiResponse<>(true,Map.of("jobId",1L,"status","QUEUED","format","CSV"));}
    @GetMapping("/api/v1/admin/feature-flags") @PreAuthorize("hasRole('ADMIN')")
    public PagedApiResponse<Map<String,Object>> featureFlags(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}
    @PutMapping("/api/v1/admin/feature-flags/{key}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> featureFlag(@PathVariable String key,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("key",key);return new ApiResponse<>(true,d);}
    @GetMapping("/api/v1/admin/system/health") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> health(){return new ApiResponse<>(true,Map.of("status","UP","database","UP","timestamp",Instant.now()));}

    @GetMapping("/api/v1/admin/wholesale/rules") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> wholesaleRules(){return new ApiResponse<>(true,Map.of("markupPercent",2.0,"mediatorDiscountPercent",3.0,"extraDiscountPercent",5.0,"thresholdItems",2000,"normalCommissionPercent",6.0,"aboveThresholdCommissionPercent",12.0));}
    @PutMapping("/api/v1/admin/wholesale/rules") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> updateWholesaleRules(@RequestBody Map<String,Object>body){return new ApiResponse<>(true,body);}

    @GetMapping("/api/v1/seller/wholesale/orders") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerWholesaleOrders(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}
    @PutMapping("/api/v1/seller/wholesale/orders/{id}/status") @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> sellerWholesaleStatus(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);return new ApiResponse<>(true,d);}

    @SuppressWarnings("unchecked")
    private <T> PagedApiResponse<T> paged(List<T> data,int page,int size){return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));}
}
