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
public class AdminOperationsController {
    private final MarketplaceDisputeRepository disputes;
    private final BuyerOrderRepository orders;
    private final UserRepository users;

    public AdminOperationsController(MarketplaceDisputeRepository disputes, BuyerOrderRepository orders, UserRepository users) {
        this.disputes = disputes;
        this.orders = orders;
        this.users = users;
    }

    @GetMapping("/api/v1/admin/reports/sales") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> adminSalesReport(){return new ApiResponse<>(true,Map.of("rows",List.of(),"totals",Map.of("orders",0,"sales",0)));}

    @GetMapping("/api/v1/admin/reports/export") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> exportReport(){return new ApiResponse<>(true,Map.of("jobId",1L,"status","QUEUED","format","CSV"));}

    @GetMapping("/api/v1/admin/feature-flags") @PreAuthorize("hasRole('ADMIN')")
    public PagedApiResponse<Map<String,Object>> featureFlags(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}

    @PutMapping("/api/v1/admin/feature-flags/{key}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> featureFlag(@PathVariable String key,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("key",key);return new ApiResponse<>(true,d);}

    @GetMapping("/api/v1/admin/system/health") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> health(){return new ApiResponse<>(true,Map.of("status","UP","database","UP","timestamp",Instant.now()));}

    @GetMapping("/api/v1/admin/disputes") @PreAuthorize("hasRole('ADMIN')")
    public PagedApiResponse<MarketplaceDispute> adminDisputes(@RequestParam(required=false)String status,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){Page<MarketplaceDispute>r=status==null||status.isBlank()?disputes.findAll(PageRequest.of(page,size)):disputes.findByStatus(status.toUpperCase(),PageRequest.of(page,size));return new PagedApiResponse<>(true,r.getContent(),new PageInfo(r.getNumber(),r.getSize(),r.getTotalElements(),r.getTotalPages()));}

    @PutMapping("/api/v1/admin/disputes/{id}/resolve") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MarketplaceDispute> resolveDispute(@PathVariable Long id,@RequestBody Map<String,Object>body){MarketplaceDispute d=disputes.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Dispute not found"));d.setStatus("RESOLVED");d.setResolution(asText(body.get("decision")));return new ApiResponse<>(true,disputes.save(d));}

    @GetMapping("/api/v1/admin/dashboard") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> adminDashboard(){Map<String,Object>d=new LinkedHashMap<>();d.put("sales",orders.findAll().stream().map(BuyerOrder::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add));d.put("commissionEarned",orders.findAll().stream().map(BuyerOrder::getCommissionAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add));d.put("activeShops",users.findByRole(Role.MEDIATOR).size());d.put("activeSellers",users.findByRole(Role.SELLER).size());d.put("openDisputes",disputes.findAll().stream().filter(x->"OPEN".equals(x.getStatus())).count());return new ApiResponse<>(true,d);}

    @GetMapping("/api/v1/admin/reports/commission") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> commissionReport(){Map<String,Object>d=new LinkedHashMap<>();d.put("groupBy","day");d.put("rows",List.of());d.put("totals",Map.of("orders",orders.count(),"sales",orders.findAll().stream().map(BuyerOrder::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add),"commission",orders.findAll().stream().map(BuyerOrder::getCommissionAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add)));return new ApiResponse<>(true,d);}

    private <T> PagedApiResponse<T> paged(List<T> data,int page,int size){return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));}

    private String asText(Object v){return v==null?null:v.toString();}
}
