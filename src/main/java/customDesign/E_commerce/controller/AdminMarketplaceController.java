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
public class AdminMarketplaceController {
    private final ProductCategoryRepository categories;
    private final DesignTypeRepository designTypes;
    private final BuyerOrderRepository orders;
    private final ProductRepository products;

    public AdminMarketplaceController(ProductCategoryRepository categories, DesignTypeRepository designTypes, BuyerOrderRepository orders, ProductRepository products) {
        this.categories = categories;
        this.designTypes = designTypes;
        this.orders = orders;
        this.products = products;
    }

    @PutMapping("/api/v1/admin/sellers/{id}/move") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> moveSeller(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);return new ApiResponse<>(true,d);}

    @PutMapping("/api/v1/admin/categories/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ProductCategory> updateCategory(@PathVariable Long id,@RequestBody Map<String,Object>body){ProductCategory c=categories.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not found"));if(body.get("name")!=null)c.setName(body.get("name").toString());if(body.get("description")!=null)c.setDescription(body.get("description").toString());if(body.get("imageUrl")!=null)c.setImageUrl(body.get("imageUrl").toString());return new ApiResponse<>(true,categories.save(c));}

    @PostMapping("/api/v1/admin/design-types") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DesignType>> createDesignType(@RequestBody Map<String,Object>body){DesignType d=new DesignType();d.setName(body.getOrDefault("name","Design").toString());Object cat=body.get("categoryId");if(cat!=null)d.setCategory(categories.findById(Long.valueOf(cat.toString())).orElseThrow());d.setOptionFieldsJson(body.get("optionFieldsJson")==null?null:body.get("optionFieldsJson").toString());d.setActive(true);return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,designTypes.save(d)));}

    @PutMapping("/api/v1/admin/design-types/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<DesignType> updateDesignType(@PathVariable Long id,@RequestBody Map<String,Object>body){DesignType d=designTypes.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Design type not found"));if(body.get("name")!=null)d.setName(body.get("name").toString());if(body.get("optionFieldsJson")!=null)d.setOptionFieldsJson(body.get("optionFieldsJson").toString());if(body.get("active")!=null)d.setActive(Boolean.parseBoolean(body.get("active").toString()));return new ApiResponse<>(true,designTypes.save(d));}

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

    private String slugify(String value) {
        if (value == null) return "shop";
        return value.toLowerCase(Locale.ROOT).trim().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    private String asText(Object value) { return value == null ? null : value.toString(); }
}
