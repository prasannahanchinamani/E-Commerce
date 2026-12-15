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
public class BuyerEngagementController {
    private final MarketplaceCouponRepository coupons;
    private final ProductRepository products;
    private final UserRepository users;
    private final WishlistEntryRepository wishlists;

    public BuyerEngagementController(MarketplaceCouponRepository coupons, ProductRepository products, UserRepository users, WishlistEntryRepository wishlists) {
        this.coupons = coupons;
        this.products = products;
        this.users = users;
        this.wishlists = wishlists;
    }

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

    @GetMapping("/api/v1/buyer/wishlist") @PreAuthorize("hasRole('BUYER')")
    public PagedApiResponse<Map<String,Object>> wishlist(Authentication auth,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
        List<Map<String,Object>> data=new ArrayList<>();
        for(WishlistEntry w:wishlists.findByBuyerEmail(auth.getName())){
            products.findById(w.getListingId()).ifPresent(p->{Map<String,Object>m=new LinkedHashMap<>();m.put("id",p.getId());m.put("title",p.getName());m.put("price",p.getPrice());m.put("categoryId",p.getCategory()==null?null:p.getCategory().getId());m.put("designTypeId",p.getDesignTypeId());m.put("bulkPrice",p.getBulkPrice());m.put("minBulkQty",p.getMinBulkQty());m.put("daysToMake",p.getDaysToMake());m.put("status",p.isActive()?"ACTIVE":"HIDDEN");data.add(m);});
        }
        return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));
    }

    @PostMapping("/api/v1/buyer/wishlist/{listingId}") @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> addWishlist(@PathVariable Long listingId,Authentication auth){
        products.findById(listingId).filter(Product::isActive).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Listing not found"));
        if(wishlists.findByBuyerEmailAndListingId(auth.getName(),listingId).isEmpty()){
            WishlistEntry w=new WishlistEntry();w.setBuyerEmail(auth.getName());w.setListingId(listingId);wishlists.save(w);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,Map.of("listingId",listingId,"saved",true)));
    }

    @DeleteMapping("/api/v1/buyer/wishlist/{listingId}") @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<Void> removeWishlist(@PathVariable Long listingId,Authentication auth){
        wishlists.findByBuyerEmailAndListingId(auth.getName(),listingId).ifPresent(w->wishlists.delete(w));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/v1/buyer/coupons/validate") @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> validateCoupon(@RequestBody Map<String,Object>body){
        String code=asText(body.get("code"));MarketplaceCoupon c=coupons.findByCodeIgnoreCase(code).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid coupon"));
        if(c.getValidTill()!=null&&c.getValidTill().isBefore(LocalDate.now()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Coupon expired");if(c.getMaxUses()!=null&&c.getUsed()!=null&&c.getUsed()>=c.getMaxUses())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Coupon usage exhausted");
        return new ApiResponse<>(true,Map.of("valid",true,"percent",c.getPercent(),"discountAmount",BigDecimal.ZERO));
    }

    private String asText(Object v){return v==null?null:v.toString();}
}
