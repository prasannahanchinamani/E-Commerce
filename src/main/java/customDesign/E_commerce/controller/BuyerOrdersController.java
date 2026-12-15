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
public class BuyerOrdersController {
    private final BuyerOrderRepository orders;
    private final MarketplaceReviewRepository reviews;
    private final UserRepository users;

    public BuyerOrdersController(BuyerOrderRepository orders, MarketplaceReviewRepository reviews, UserRepository users) {
        this.orders = orders;
        this.reviews = reviews;
        this.users = users;
    }

    @GetMapping("/api/v1/buyer/orders/{id}/messages") @PreAuthorize("hasRole('BUYER')")
    public PagedApiResponse<Map<String,Object>> buyerMessages(@PathVariable Long id,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}

    @PostMapping("/api/v1/buyer/orders/{id}/messages") @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> buyerMessage(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("orderId",id);d.put("sentAt",Instant.now());return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}

    @GetMapping("/api/v1/buyer/orders/{id}/invoice")
    @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> invoice(@PathVariable Long id, Authentication auth) {
        BuyerOrder o = orders.findByIdAndBuyerEmail(id, auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        return new ApiResponse<>(true, Map.of("invoiceNo", "INV-2026-" + String.format("%04d", o.getId()), "url", "/invoices/" + o.getId() + ".pdf"));
    }

    @PostMapping("/api/v1/buyer/orders/{id}/review")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> review(@PathVariable Long id,
                                                                   @RequestBody Map<String,Object> body,
                                                                   Authentication auth) {
        orders.findByIdAndBuyerEmail(id, auth.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if (reviews.findByOrderId(id).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Review already submitted");
        if (body.get("rating") == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating is required");
        int rating;
        try { rating = Integer.parseInt(body.get("rating").toString()); }
        catch (NumberFormatException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid rating"); }
        if (rating < 1 || rating > 5) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be from 1 to 5");

        MarketplaceReview review = new MarketplaceReview();
        review.setOrderId(id);
        review.setRating(rating);
        review.setComment(body.get("comment") == null ? null : body.get("comment").toString());
        review.setAuthorEmail(auth.getName());
        review = reviews.save(review);

        Map<String,Object> data = new LinkedHashMap<>();
        data.put("id", review.getId());
        data.put("orderId", id);
        data.put("rating", rating);
        data.put("comment", review.getComment());
        data.put("author", users.findByEmail(auth.getName()).map(User::getName).orElse("Buyer"));
        data.put("createdAt", review.getCreatedAt());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    private <T> PagedApiResponse<T> paged(List<T> data,int page,int size){return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));}
}
