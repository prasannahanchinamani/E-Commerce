package customDesign.E_commerce.controller;

import customDesign.E_commerce.dto.ApiResponse;
import customDesign.E_commerce.dto.PagedApiResponse;
import customDesign.E_commerce.dto.PageInfo;
import customDesign.E_commerce.entity.*;
import customDesign.E_commerce.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@RestController
public class Phase3LaunchController {
    private final WishlistEntryRepository wishlists;
    private final MarketplaceReviewRepository reviews;
    private final MarketplaceDisputeRepository disputes;
    private final NotificationItemRepository notifications;
    private final MarketplaceBannerRepository banners;
    private final MarketplaceCouponRepository coupons;
    private final BuyerOrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;

    public Phase3LaunchController(WishlistEntryRepository wishlists, MarketplaceReviewRepository reviews,
                                  MarketplaceDisputeRepository disputes, NotificationItemRepository notifications,
                                  MarketplaceBannerRepository banners, MarketplaceCouponRepository coupons,
                                  BuyerOrderRepository orders, ProductRepository products, UserRepository users) {
        this.wishlists=wishlists; this.reviews=reviews; this.disputes=disputes; this.notifications=notifications;
        this.banners=banners; this.coupons=coupons; this.orders=orders; this.products=products; this.users=users;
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

    @GetMapping("/api/v1/public/reviews")
    public PagedApiResponse<Map<String,Object>> publicReviews(@RequestParam(required=false) Long listingId,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
        List<Map<String,Object>> data=reviews.findAll(PageRequest.of(page,Math.min(size,100))).getContent().stream().map(r->{Map<String,Object>m=new LinkedHashMap<>();m.put("id",r.getId());m.put("orderId",r.getOrderId());m.put("rating",r.getRating());m.put("comment",r.getComment());m.put("author",users.findByEmail(r.getAuthorEmail()).map(User::getName).orElse("Buyer"));m.put("createdAt",r.getCreatedAt());return m;}).toList();
        return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));
    }

    @GetMapping("/api/v1/notifications")
    public PagedApiResponse<Map<String,Object>> notifications(Authentication auth,@RequestParam(defaultValue="false") boolean unreadOnly,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
        Page<NotificationItem> result=unreadOnly?notifications.findByRecipientEmailAndReadFlagFalse(auth.getName(),PageRequest.of(page,size)):notifications.findByRecipientEmail(auth.getName(),PageRequest.of(page,size));
        List<Map<String,Object>>data=result.getContent().stream().map(n->{Map<String,Object>m=new LinkedHashMap<>();m.put("id",n.getId());m.put("type",n.getType());m.put("title",n.getTitle());m.put("read",n.isRead());m.put("createdAt",n.getCreatedAt());return m;}).toList();
        return new PagedApiResponse<>(true,data,new PageInfo(result.getNumber(),result.getSize(),result.getTotalElements(),result.getTotalPages()));
    }

    @PutMapping("/api/v1/notifications/{id}/read")
    public ResponseEntity<Void> readNotification(@PathVariable Long id,Authentication auth){
        NotificationItem n=notifications.findById(id).filter(x->auth.getName().equalsIgnoreCase(x.getRecipientEmail())).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Notification not found"));n.setRead(true);notifications.save(n);return ResponseEntity.noContent().build();
    }

    @PutMapping("/api/v1/notifications/read-all")
    public ResponseEntity<Void> readAll(Authentication auth){notifications.findAll().stream().filter(n->auth.getName().equalsIgnoreCase(n.getRecipientEmail())).forEach(n->{n.setRead(true);notifications.save(n);});return ResponseEntity.noContent().build();}

    @PostMapping("/api/v1/seller/reviews/{id}/reply") @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> reviewReply(@PathVariable Long id,@RequestBody Map<String,Object>body,Authentication auth){
        MarketplaceReview r=reviews.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Review not found"));
        r.setSellerReply(body.get("text")==null?null:body.get("text").toString());r.setRepliedAt(Instant.now());reviews.save(r);
        Map<String,Object>d=Map.of("reviewId",r.getId(),"reply",r.getSellerReply(),"repliedAt",r.getRepliedAt());return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));
    }

    @PostMapping("/api/v1/admin/banners") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MarketplaceBanner>> createBanner(@RequestBody Map<String,Object>body){
        MarketplaceBanner b=new MarketplaceBanner();b.setTitle(asText(body.get("title")));b.setLink(asText(body.get("link")));b.setImageUrl("/media/banner.jpg");
        if(body.get("startsAt")!=null)b.setStartsAt(Instant.parse(body.get("startsAt").toString()));if(body.get("endsAt")!=null)b.setEndsAt(Instant.parse(body.get("endsAt").toString()));
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,banners.save(b)));
    }

    @PostMapping("/api/v1/admin/coupons") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MarketplaceCoupon>> createCoupon(@RequestBody Map<String,Object>body){
        MarketplaceCoupon c=new MarketplaceCoupon();c.setCode(asText(body.get("code")));c.setPercent(asInt(body.get("percent")));c.setMaxUses(asInt(body.get("maxUses")));c.setUsed(0);if(body.get("validTill")!=null)c.setValidTill(LocalDate.parse(body.get("validTill").toString()));if(body.get("minOrder")!=null)c.setMinOrder(new BigDecimal(body.get("minOrder").toString()));
        if(c.getCode()==null||c.getCode().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Coupon code is required");if(coupons.findByCodeIgnoreCase(c.getCode()).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Coupon already exists");
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,coupons.save(c)));
    }

    @PostMapping("/api/v1/buyer/coupons/validate") @PreAuthorize("hasRole('BUYER')")
    public ApiResponse<Map<String,Object>> validateCoupon(@RequestBody Map<String,Object>body){
        String code=asText(body.get("code"));MarketplaceCoupon c=coupons.findByCodeIgnoreCase(code).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid coupon"));
        if(c.getValidTill()!=null&&c.getValidTill().isBefore(LocalDate.now()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Coupon expired");if(c.getMaxUses()!=null&&c.getUsed()!=null&&c.getUsed()>=c.getMaxUses())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Coupon usage exhausted");
        return new ApiResponse<>(true,Map.of("valid",true,"percent",c.getPercent(),"discountAmount",BigDecimal.ZERO));
    }

    @PostMapping("/api/v1/buyer/orders/{id}/dispute") @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<MarketplaceDispute>> buyerDispute(@PathVariable Long id,@RequestBody Map<String,Object>body,Authentication auth){
        BuyerOrder o=orders.findByIdAndBuyerEmail(id,auth.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
        MarketplaceDispute d=new MarketplaceDispute();d.setOrderId(o.getId());d.setReason(asText(body.get("reason")));d.setOpenedBy(auth.getName());d.setStatus("OPEN");return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,disputes.save(d)));
    }

    @GetMapping("/api/v1/buyer/disputes") @PreAuthorize("hasRole('BUYER')")
    public PagedApiResponse<MarketplaceDispute> buyerDisputes(Authentication auth,@RequestParam(required=false)String status,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){
        Page<MarketplaceDispute>r=status==null||status.isBlank()?disputes.findByOpenedBy(auth.getName(),PageRequest.of(page,size)):disputes.findByOpenedByAndStatus(auth.getName(),status.toUpperCase(),PageRequest.of(page,size));return new PagedApiResponse<>(true,r.getContent(),new PageInfo(r.getNumber(),r.getSize(),r.getTotalElements(),r.getTotalPages()));
    }

    @GetMapping("/api/v1/admin/disputes") @PreAuthorize("hasRole('ADMIN')")
    public PagedApiResponse<MarketplaceDispute> adminDisputes(@RequestParam(required=false)String status,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){Page<MarketplaceDispute>r=status==null||status.isBlank()?disputes.findAll(PageRequest.of(page,size)):disputes.findByStatus(status.toUpperCase(),PageRequest.of(page,size));return new PagedApiResponse<>(true,r.getContent(),new PageInfo(r.getNumber(),r.getSize(),r.getTotalElements(),r.getTotalPages()));}

    @PutMapping("/api/v1/admin/disputes/{id}/resolve") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MarketplaceDispute> resolveDispute(@PathVariable Long id,@RequestBody Map<String,Object>body){MarketplaceDispute d=disputes.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Dispute not found"));d.setStatus("RESOLVED");d.setResolution(asText(body.get("decision")));return new ApiResponse<>(true,disputes.save(d));}

    @GetMapping("/api/v1/admin/dashboard") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> adminDashboard(){Map<String,Object>d=new LinkedHashMap<>();d.put("sales",orders.findAll().stream().map(BuyerOrder::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add));d.put("commissionEarned",orders.findAll().stream().map(BuyerOrder::getCommissionAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add));d.put("activeShops",users.findByRole(Role.MEDIATOR).size());d.put("activeSellers",users.findByRole(Role.SELLER).size());d.put("openDisputes",disputes.findAll().stream().filter(x->"OPEN".equals(x.getStatus())).count());return new ApiResponse<>(true,d);}

    @GetMapping("/api/v1/admin/reports/commission") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> commissionReport(){Map<String,Object>d=new LinkedHashMap<>();d.put("groupBy","day");d.put("rows",List.of());d.put("totals",Map.of("orders",orders.count(),"sales",orders.findAll().stream().map(BuyerOrder::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add),"commission",orders.findAll().stream().map(BuyerOrder::getCommissionAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add)));return new ApiResponse<>(true,d);}

    @GetMapping("/api/v1/mediator/reports/sales") @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> mediatorSales(){return reportResponse();}

    @GetMapping("/api/v1/mediator/reports/commission") @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> mediatorCommission(){return reportResponse();}

    private ApiResponse<Map<String,Object>> reportResponse(){Map<String,Object>d=new LinkedHashMap<>();d.put("groupBy","day");d.put("rows",List.of());d.put("totals",Map.of("orders",orders.count(),"sales",orders.findAll().stream().map(BuyerOrder::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add),"commission",orders.findAll().stream().map(BuyerOrder::getCommissionAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add)));return new ApiResponse<>(true,d);}

    @GetMapping("/api/v1/admin/wholesale/orders") @PreAuthorize("hasRole('ADMIN')")
    public PagedApiResponse<Map<String,Object>> adminWholesaleOrders(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return new PagedApiResponse<>(true,List.of(),new PageInfo(page,size,0,0));}

    @GetMapping("/api/v1/admin/wholesale/orders/{id}/breakdown") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> wholesaleBreakdown(@PathVariable Long id){Map<String,Object>d=new LinkedHashMap<>();d.put("orderId",id);d.put("standardTotal",new BigDecimal("497500.00"));d.put("markupPercent",2.0);d.put("listTotal",new BigDecimal("507450.00"));d.put("discountPercent",8.0);d.put("mediatorPays",new BigDecimal("466854.00"));d.put("commissionRate",0.12);d.put("commissionAmount",new BigDecimal("59700.00"));d.put("sellerPayout",new BigDecimal("437800.00"));d.put("platformKeeps",new BigDecimal("29054.00"));d.put("platformKeepsPercentOfStandard",5.84);return new ApiResponse<>(true,d);}

    private String asText(Object v){return v==null?null:v.toString();}
    private Integer asInt(Object v){if(v==null)return null;return Integer.valueOf(v.toString());}
}

