package customDesign.E_commerce.controller;

import customDesign.E_commerce.dto.ApiResponse;
import customDesign.E_commerce.dto.PageInfo;
import customDesign.E_commerce.dto.PagedApiResponse;
import customDesign.E_commerce.entity.BuyerOrder;
import customDesign.E_commerce.entity.OrderStatus;
import customDesign.E_commerce.entity.User;
import customDesign.E_commerce.repository.BuyerOrderRepository;
import customDesign.E_commerce.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class SellerFinanceController {
    private final BuyerOrderRepository orders;
    private final UserRepository users;

    public SellerFinanceController(BuyerOrderRepository orders, UserRepository users) {
        this.orders = orders;
        this.users = users;
    }

    @GetMapping("/api/v1/seller/statements") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerStatements(Authentication auth,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return paged(List.of(), page, size);
    }

    @GetMapping("/api/v1/seller/payouts") @PreAuthorize("hasRole('SELLER')")
    public PagedApiResponse<Map<String,Object>> sellerPayouts(Authentication auth,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        List<Map<String,Object>> data = orders.findAll().stream()
                .filter(o -> auth.getName().equalsIgnoreCase(o.getSellerEmail()))
                .map(o -> {
                    Map<String,Object> m = new LinkedHashMap<>();
                    m.put("id", o.getId());
                    m.put("sellerId", users.findByEmail(auth.getName()).map(User::getId).orElse(null));
                    m.put("orderId", o.getId());
                    m.put("gross", o.getAmount());
                    m.put("commission", o.getCommissionAmount());
                    m.put("net", o.getSellerPayout());
                    m.put("status", "PENDING");
                    m.put("dueOn", "2026-12-28");
                    return m;
                }).toList();
        return new PagedApiResponse<>(true, data, new PageInfo(page, size, data.size(), data.isEmpty() ? 0 : 1));
    }

    @GetMapping("/api/v1/seller/earnings") @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> earnings(Authentication auth) {
        List<BuyerOrder> mine = orders.findAll().stream()
                .filter(o -> auth.getName().equalsIgnoreCase(o.getSellerEmail())).toList();
        BigDecimal pending = mine.stream().filter(o -> o.getStatus() == OrderStatus.PAID)
                .map(BuyerOrder::getSellerPayout).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ApiResponse<>(true, Map.of("pending", pending, "available", BigDecimal.ZERO,
                "paid", BigDecimal.ZERO, "commissionPaid", BigDecimal.ZERO, "currency", "INR"));
    }

    private <T> PagedApiResponse<T> paged(List<T> data,int page,int size) {
        return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));
    }
}
