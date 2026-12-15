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
public class BuyerDisputesController {
    private final MarketplaceDisputeRepository disputes;
    private final BuyerOrderRepository orders;

    public BuyerDisputesController(MarketplaceDisputeRepository disputes, BuyerOrderRepository orders) {
        this.disputes = disputes;
        this.orders = orders;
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

    private String asText(Object v){return v==null?null:v.toString();}
}
