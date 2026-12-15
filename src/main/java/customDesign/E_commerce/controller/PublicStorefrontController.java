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
public class PublicStorefrontController {
    private final ProductRepository products;
    private final UserRepository users;

    public PublicStorefrontController(ProductRepository products, UserRepository users) {
        this.products = products;
        this.users = users;
    }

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

    private String slugify(String value) {
        if (value == null) return "shop";
        return value.toLowerCase(Locale.ROOT).trim().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}
