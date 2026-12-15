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
public class AdminCampaignsController {
    private final MarketplaceBannerRepository banners;
    private final MarketplaceCouponRepository coupons;

    public AdminCampaignsController(MarketplaceBannerRepository banners, MarketplaceCouponRepository coupons) {
        this.banners = banners;
        this.coupons = coupons;
    }

    @PutMapping("/api/v1/admin/banners/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> updateBanner(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);return new ApiResponse<>(true,d);}

    @PostMapping("/api/v1/admin/campaigns") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> campaign(@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);d.put("status","SCHEDULED");return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}

    @PutMapping("/api/v1/admin/featured") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> featured(@RequestBody Map<String,Object>body){return new ApiResponse<>(true,body);}

    @PostMapping("/api/v1/admin/broadcasts") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> broadcast(@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);d.put("status","QUEUED");return ResponseEntity.status(HttpStatus.ACCEPTED).body(new ApiResponse<>(true,d));}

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

    private String asText(Object v){return v==null?null:v.toString();}

    private Integer asInt(Object v){if(v==null)return null;return Integer.valueOf(v.toString());}
}
