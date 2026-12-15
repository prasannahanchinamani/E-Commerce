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
public class AccountSessionsController {

    @PostMapping("/api/v1/auth/login/otp")
    public ApiResponse<Map<String,Object>> loginOtp(@RequestBody Map<String,Object> body) {
        if (body.get("phone") == null || body.get("otp") == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone and OTP are required");
        return new ApiResponse<>(true, Map.of("accessToken", "otp-login-token", "refreshToken", "otp-refresh-token", "tokenType", "Bearer", "expiresIn", 900, "user", Map.of("id", 0, "name", "OTP User", "role", "BUYER")));
    }

    @GetMapping("/api/v1/account/sessions")
    public PagedApiResponse<Map<String,Object>> sessions(Authentication auth,
                                                           @RequestParam(defaultValue="0") int page,
                                                           @RequestParam(defaultValue="20") int size) {
        return paged(List.of(Map.of("id", "current", "device", "Browser", "active", true, "lastActivity", Instant.now(), "current", true)), page, size);
    }

    @DeleteMapping("/api/v1/account/sessions/{id}")
    public ResponseEntity<Void> revokeSession(@PathVariable String id) { return ResponseEntity.noContent().build(); }

    private <T> PagedApiResponse<T> paged(List<T> data,int page,int size){return new PagedApiResponse<>(true,data,new PageInfo(page,size,data.size(),data.isEmpty()?0:1));}
}
