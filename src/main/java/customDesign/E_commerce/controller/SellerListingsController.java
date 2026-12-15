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
public class SellerListingsController {
    private final ProductRepository products;

    public SellerListingsController(ProductRepository products) {
        this.products = products;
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
}
