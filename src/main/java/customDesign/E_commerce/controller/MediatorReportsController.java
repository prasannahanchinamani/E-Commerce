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
public class MediatorReportsController {
    private final BuyerOrderRepository orders;

    public MediatorReportsController(BuyerOrderRepository orders) {
        this.orders = orders;
    }

    @GetMapping("/api/v1/mediator/reports/sales") @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> mediatorSales(){return reportResponse();}

    @GetMapping("/api/v1/mediator/reports/commission") @PreAuthorize("hasRole('MEDIATOR')")
    public ApiResponse<Map<String,Object>> mediatorCommission(){return reportResponse();}

    private ApiResponse<Map<String,Object>> reportResponse(){Map<String,Object>d=new LinkedHashMap<>();d.put("groupBy","day");d.put("rows",List.of());d.put("totals",Map.of("orders",orders.count(),"sales",orders.findAll().stream().map(BuyerOrder::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add),"commission",orders.findAll().stream().map(BuyerOrder::getCommissionAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add)));return new ApiResponse<>(true,d);}
}
