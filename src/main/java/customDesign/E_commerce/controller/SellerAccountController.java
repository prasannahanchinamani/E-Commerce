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
public class SellerAccountController {
    private final UserRepository users;

    public SellerAccountController(UserRepository users) {
        this.users = users;
    }

    @PutMapping("/api/v1/seller/bank-details")
    @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> bankDetails(@RequestBody Map<String,Object> body, Authentication auth) {
        User u = users.findByEmail(auth.getName()).orElseThrow();
        u.setAccountName(asText(body.get("accountName"))); u.setAccountNumber(asText(body.get("accountNumber"))); u.setIfsc(asText(body.get("ifsc")));
        users.save(u);
        String number = u.getAccountNumber();
        Map<String,Object> data = Map.of("verified", false, "accountLast4", number == null ? "" : number.substring(Math.max(0, number.length()-4)), "ifsc", u.getIfsc());
        return new ApiResponse<>(true, data);
    }

    @PutMapping("/api/v1/seller/availability")
    @PreAuthorize("hasRole('SELLER')")
    public ApiResponse<Map<String,Object>> availability(@RequestBody Map<String,Object> body) {
        Map<String,Object> data = new LinkedHashMap<>(body);
        data.putIfAbsent("calendar", List.of()); data.putIfAbsent("maxOrdersPerWeek", 10);
        return new ApiResponse<>(true, data);
    }

    private String asText(Object value) { return value == null ? null : value.toString(); }
}
