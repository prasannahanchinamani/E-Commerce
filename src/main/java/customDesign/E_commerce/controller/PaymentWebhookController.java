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
public class PaymentWebhookController {

    @PostMapping("/api/v1/public/payments/webhook")
    public ApiResponse<Map<String,Object>> paymentWebhook(@RequestHeader(value="X-Gateway-Signature", required=false) String signature,
                                                           @RequestBody Map<String,Object> body) {
        if (signature == null || signature.isBlank()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway signature");
        return new ApiResponse<>(true, Map.of("received", true));
    }
}
