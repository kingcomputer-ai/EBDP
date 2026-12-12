package com.ebdp.controller;

import com.ebdp.dto.*;
import com.ebdp.security.UserPrincipal;
import com.ebdp.service.RepairPaymentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RepairPaymentController {
    private final RepairPaymentService service;
    public RepairPaymentController(RepairPaymentService service){this.service=service;}

    @PostMapping("/customer/repair-requests/{requestId}/payments")
    @PreAuthorize("hasRole('CUSTOMER')")
    public RepairPaymentResponse create(@AuthenticationPrincipal UserPrincipal p,@PathVariable Long requestId,
            @Valid @RequestBody CreateRepairPaymentRequest input){return service.create(p.getId(),requestId,input);}

    @GetMapping("/customer/payments")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<RepairPaymentResponse> mine(@AuthenticationPrincipal UserPrincipal p){return service.mine(p.getId());}

    @GetMapping("/admin/payments")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RepairPaymentResponse> all(){return service.all();}

    @PutMapping("/admin/payments/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RepairPaymentResponse review(@PathVariable Long id,@Valid @RequestBody UpdateRepairPaymentRequest input){
        return service.review(id,input);
    }
}