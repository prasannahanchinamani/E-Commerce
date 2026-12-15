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
public class SellerRequestsController {

    @GetMapping("/api/v1/seller/requests") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerRequests(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}

    @PostMapping("/api/v1/seller/requests/{id}/quotes") @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> sellerRequestQuote(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);d.put("requestId",id);d.put("status","SENT");return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}

    @PutMapping("/api/v1/seller/quotes/{id}") @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> sellerUpdateQuote(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);d.put("status","UPDATED");return new ApiResponse<>(true,d);}

    @GetMapping("/api/v1/seller/quotes") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerQuotes(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}

    @GetMapping("/api/v1/seller/bulk-requests") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerBulkRequests(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}

    @PostMapping("/api/v1/seller/bulk-requests/{id}/quotes") @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> sellerBulkQuote(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);d.put("requestId",id);d.put("status","SENT");return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}

    private <T> PagedApiResponse<T> paged(List<T> data,int page,int size){return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));}
}
