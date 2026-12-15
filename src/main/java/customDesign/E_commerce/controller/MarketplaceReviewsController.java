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
public class MarketplaceReviewsController {
    private final MarketplaceReviewRepository reviews;
    private final UserRepository users;

    public MarketplaceReviewsController(MarketplaceReviewRepository reviews, UserRepository users) {
        this.reviews = reviews;
        this.users = users;
    }

    @GetMapping("/api/v1/public/reviews")
    public PagedApiResponse<Map<String,Object>> publicReviews(@RequestParam(required=false) Long listingId,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
        List<Map<String,Object>> data=reviews.findAll(PageRequest.of(page,Math.min(size,100))).getContent().stream().map(r->{Map<String,Object>m=new LinkedHashMap<>();m.put("id",r.getId());m.put("orderId",r.getOrderId());m.put("rating",r.getRating());m.put("comment",r.getComment());m.put("author",users.findByEmail(r.getAuthorEmail()).map(User::getName).orElse("Buyer"));m.put("createdAt",r.getCreatedAt());return m;}).toList();
        return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));
    }

    @PostMapping("/api/v1/seller/reviews/{id}/reply") @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> reviewReply(@PathVariable Long id,@RequestBody Map<String,Object>body,Authentication auth){
        MarketplaceReview r=reviews.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Review not found"));
        r.setSellerReply(body.get("text")==null?null:body.get("text").toString());r.setRepliedAt(Instant.now());reviews.save(r);
        Map<String,Object>d=Map.of("reviewId",r.getId(),"reply",r.getSellerReply(),"repliedAt",r.getRepliedAt());return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));
    }
}
