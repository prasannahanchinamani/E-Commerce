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
public class SellerWholesaleController {

    @GetMapping("/api/v1/seller/wholesale/orders") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerWholesaleOrders(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}

    @PutMapping("/api/v1/seller/wholesale/orders/{id}/status") @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> sellerWholesaleStatus(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);return new ApiResponse<>(true,d);}

    private <T> PagedApiResponse<T> paged(List<T> data,int page,int size){return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));}
}
