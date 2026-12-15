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
public class SellerOrdersController {
    private final BuyerOrderRepository orders;

    public SellerOrdersController(BuyerOrderRepository orders) {
        this.orders = orders;
    }

    @GetMapping("/api/v1/seller/orders/{id}/messages") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerMessages(@PathVariable Long id,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}

    @PostMapping("/api/v1/seller/orders/{id}/messages") @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> sellerMessage(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("orderId",id);d.put("sentAt",Instant.now());return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}

    @GetMapping("/api/v1/seller/orders")
    @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<BuyerOrder> sellerOrders(Authentication auth,
                                                      @RequestParam(required=false) String status,
                                                      @RequestParam(defaultValue="0") int page,
                                                      @RequestParam(defaultValue="20") int size) {
        List<BuyerOrder> data = orders.findAll().stream()
                .filter(o -> auth.getName().equalsIgnoreCase(o.getSellerEmail())).toList();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    @GetMapping("/api/v1/seller/orders/{id}")
    @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<BuyerOrder> sellerOrder(@PathVariable Long id, Authentication auth) {
        BuyerOrder o = orders.findAll().stream().filter(x -> x.getId().equals(id) && auth.getName().equalsIgnoreCase(x.getSellerEmail()))
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        return new ApiResponse<>(true, o);
    }

    @PutMapping("/api/v1/seller/orders/{id}/status")
    @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<BuyerOrder> sellerOrderStatus(@PathVariable Long id,
                                                      @RequestBody Map<String,Object> body,
                                                      Authentication auth) {
        BuyerOrder o = orders.findAll().stream().filter(x -> x.getId().equals(id) && auth.getName().equalsIgnoreCase(x.getSellerEmail()))
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        try { o.setStatus(OrderStatus.valueOf(body.getOrDefault("status", "IN_PRODUCTION").toString().toUpperCase())); }
        catch (IllegalArgumentException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid order status"); }
        o.setTrackingInfo(body.get("trackingInfo") == null ? o.getTrackingInfo() : body.get("trackingInfo").toString());
        return new ApiResponse<>(true, orders.save(o));
    }

    @PostMapping("/api/v1/seller/orders/{id}/progress")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> sellerProgress(@PathVariable Long id,
                                                                          @RequestBody Map<String,Object> body,
                                                                          Authentication auth) {
        orders.findAll().stream().filter(x -> x.getId().equals(id) && auth.getName().equalsIgnoreCase(x.getSellerEmail())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        Map<String,Object> data = Map.of("id", System.nanoTime(), "orderId", id, "note", body.getOrDefault("note", "Progress updated"), "imageUrls", List.of(), "postedAt", Instant.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    @PostMapping("/api/v1/seller/orders/{id}/delivery-proof")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> deliveryProof(@PathVariable Long id,
                                                                          @RequestBody Map<String,Object> body,
                                                                          Authentication auth) {
        BuyerOrder o = orders.findAll().stream().filter(x -> x.getId().equals(id) && auth.getName().equalsIgnoreCase(x.getSellerEmail())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        o.setStatus(OrderStatus.DELIVERED); o.setTrackingInfo(body.get("trackingNumber") == null ? null : body.get("trackingNumber").toString()); orders.save(o);
        Map<String,Object> data = Map.of("orderId", id, "status", "DELIVERED", "trackingNumber", body.getOrDefault("trackingNumber", ""), "proofUrls", List.of());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, data));
    }

    private <T> PagedApiResponse<T> paged(List<T> data,int page,int size){return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));}
}
