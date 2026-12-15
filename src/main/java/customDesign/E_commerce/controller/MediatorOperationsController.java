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
public class MediatorOperationsController {
    private final BuyerOrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;

    public MediatorOperationsController(BuyerOrderRepository orders, ProductRepository products, UserRepository users) {
        this.orders = orders;
        this.products = products;
        this.users = users;
    }

    @PostMapping("/api/v1/mediator/collections") @PreAuthorize("hasRole('MEDIATOR')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> createCollection(@RequestBody Map<String,Object> body) { Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d)); }

    @PutMapping("/api/v1/mediator/collections/{id}") @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> updateCollection(@PathVariable Long id,@RequestBody Map<String,Object> body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);return new ApiResponse<>(true,d);}

    @DeleteMapping("/api/v1/mediator/collections/{id}") @PreAuthorize("hasRole('MEDIATOR')")
    public ResponseEntity<Void> deleteCollection(@PathVariable Long id){return ResponseEntity.noContent().build();}

    @GetMapping("/api/v1/mediator/sellers/{id}/performance") @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> sellerPerformance(@PathVariable Long id){return new ApiResponse<>(true,Map.of("sellerId",id,"orders",0,"onTimeRate",100.0,"rating",null));}

    @GetMapping("/api/v1/mediator/disputes") @PreAuthorize("hasRole('MEDIATOR')")
    public PagedApiResponse<Map<String,Object>> mediatorDisputes(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return paged(List.of(),page,size);}

    @PutMapping("/api/v1/mediator/disputes/{id}/recommend") @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> recommendDispute(@PathVariable Long id,@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",id);d.put("status","RECOMMENDED");return new ApiResponse<>(true,d);}

    @PostMapping("/api/v1/mediator/announcements") @PreAuthorize("hasRole('MEDIATOR')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> announcement(@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}

    @PostMapping("/api/v1/mediator/promotions") @PreAuthorize("hasRole('MEDIATOR')")
    public ResponseEntity<ApiResponse<Map<String,Object>>> promotion(@RequestBody Map<String,Object>body){Map<String,Object>d=new LinkedHashMap<>(body);d.put("id",1L);return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true,d));}

    @GetMapping("/api/v1/mediator/shop")
    @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> mediatorShop(Authentication auth) {
        User u = users.findByEmail(auth.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mediator not found"));
        return new ApiResponse<>(true, shopMap(u));
    }

    @PutMapping("/api/v1/mediator/shop")
    @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> updateMediatorShop(Authentication auth, @RequestBody Map<String,Object> body) {
        User u = users.findByEmail(auth.getName()).orElseThrow();
        if (body.get("name") != null) u.setShopName(asText(body.get("name")));
        if (body.get("story") != null) u.setStory(asText(body.get("story")));
        users.save(u);
        return new ApiResponse<>(true, shopMap(u));
    }

    @GetMapping("/api/v1/mediator/listings")
    @PreAuthorize("hasRole('MEDIATOR')")
    public PagedApiResponse<Product> mediatorListings(@RequestParam(defaultValue="0") int page,
                                                       @RequestParam(defaultValue="20") int size) {
        List<Product> data = products.findAll();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    @GetMapping("/api/v1/mediator/orders")
    @PreAuthorize("hasRole('MEDIATOR')")
    public PagedApiResponse<BuyerOrder> mediatorOrders(Authentication auth,
                                                        @RequestParam(defaultValue="0") int page,
                                                        @RequestParam(defaultValue="20") int size) {
        List<BuyerOrder> data = orders.findAll();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    private <T> PagedApiResponse<T> paged(List<T> data,int page,int size){return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));}

    private Map<String,Object> shopMap(User u) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", u.getId()); m.put("slug", slugify(u.getShopName() == null ? u.getName() : u.getShopName()));
        m.put("name", u.getShopName() == null ? u.getName() : u.getShopName()); m.put("story", u.getStory());
        m.put("sellerCount", users.findByMediatorIdAndRole(u.getId(), Role.SELLER).size());
        return m;
    }

    private String slugify(String value) {
        if (value == null) return "shop";
        return value.toLowerCase(Locale.ROOT).trim().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    private String asText(Object value) { return value == null ? null : value.toString(); }
}
