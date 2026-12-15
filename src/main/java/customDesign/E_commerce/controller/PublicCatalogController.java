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
public class PublicCatalogController {
    private final ProductRepository products;

    public PublicCatalogController(ProductRepository products) {
        this.products = products;
    }

    @GetMapping("/api/v1/public/search/suggest")
    public ApiResponse<List<String>> searchSuggest(@RequestParam(required=false) String q) {
        List<String> suggestions = products.findAll().stream().map(Product::getName).filter(Objects::nonNull)
                .filter(n -> q == null || q.isBlank() || n.toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))).distinct().limit(10).toList();
        return new ApiResponse<>(true, suggestions);
    }
}
