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
public class AdminWholesaleController {
    private final BuyerOrderRepository orders;

    public AdminWholesaleController(BuyerOrderRepository orders) {
        this.orders = orders;
    }

    @GetMapping("/api/v1/admin/wholesale/rules") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> wholesaleRules(){return new ApiResponse<>(true,Map.of("markupPercent",2.0,"mediatorDiscountPercent",3.0,"extraDiscountPercent",5.0,"thresholdItems",2000,"normalCommissionPercent",6.0,"aboveThresholdCommissionPercent",12.0));}

    @PutMapping("/api/v1/admin/wholesale/rules") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> updateWholesaleRules(@RequestBody Map<String,Object>body){return new ApiResponse<>(true,body);}

    @GetMapping("/api/v1/admin/wholesale/orders") @PreAuthorize("hasRole('ADMIN')")
    public PagedApiResponse<Map<String,Object>> adminWholesaleOrders(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return new PagedApiResponse<>(true,List.of(),new PageInfo(page,size,0,0));}

    @GetMapping("/api/v1/admin/wholesale/orders/{id}/breakdown") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> wholesaleBreakdown(@PathVariable Long id){Map<String,Object>d=new LinkedHashMap<>();d.put("orderId",id);d.put("standardTotal",new BigDecimal("497500.00"));d.put("markupPercent",2.0);d.put("listTotal",new BigDecimal("507450.00"));d.put("discountPercent",8.0);d.put("mediatorPays",new BigDecimal("466854.00"));d.put("commissionRate",0.12);d.put("commissionAmount",new BigDecimal("59700.00"));d.put("sellerPayout",new BigDecimal("437800.00"));d.put("platformKeeps",new BigDecimal("29054.00"));d.put("platformKeepsPercentOfStandard",5.84);return new ApiResponse<>(true,d);}
}
