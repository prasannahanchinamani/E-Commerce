package customDesign.E_commerce.controller;

import customDesign.E_commerce.dto.ApiResponse;
import customDesign.E_commerce.dto.PageInfo;
import customDesign.E_commerce.dto.PagedApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class SellerMarketingController {

    @PostMapping("/api/v1/seller/promo-codes") @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> sellerPromo(@RequestBody Map<String,Object> body) {
        Map<String,Object> data = new LinkedHashMap<>(body); data.put("id", 1L); data.put("status", "ACTIVE");
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    @GetMapping("/api/v1/seller/promo-codes") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerPromos(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return paged(List.of(), page, size);
    }

    @GetMapping("/api/v1/seller/analytics") @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> sellerAnalytics(org.springframework.security.core.Authentication auth) {
        return new ApiResponse<>(true, Map.of("views", 0, "orders", 0, "conversion", 0.0, "revenue", 0));
    }

    @PostMapping("/api/v1/seller/share-card") @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> sellerShareCard(@RequestBody Map<String,Object> body) {
        return new ApiResponse<>(true, Map.of("url", "/share/" + body.getOrDefault("listingId", 1)));
    }

    private <T> PagedApiResponse<T> paged(List<T> data,int page,int size) {
        return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));
    }
}
