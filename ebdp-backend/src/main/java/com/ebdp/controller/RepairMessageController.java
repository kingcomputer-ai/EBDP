package com.ebdp.controller;

import com.ebdp.dto.*;
import com.ebdp.security.UserPrincipal;
import com.ebdp.service.RepairMessageService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RepairMessageController {
    private final RepairMessageService service;
    public RepairMessageController(RepairMessageService service){this.service=service;}

    @GetMapping("/customer/repair-requests/{id}/messages")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<RepairMessageResponse> customerThread(@AuthenticationPrincipal UserPrincipal p,@PathVariable Long id){return service.customerThread(p.getId(),id);}
    @PostMapping("/customer/repair-requests/{id}/messages")
    @PreAuthorize("hasRole('CUSTOMER')")
    public RepairMessageResponse customerSend(@AuthenticationPrincipal UserPrincipal p,@PathVariable Long id,@Valid @RequestBody SendRepairMessageRequest input){return service.customerSend(p.getId(),id,input);}

    @GetMapping("/technician/repair-requests/{id}/messages")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public List<RepairMessageResponse> technicianThread(@AuthenticationPrincipal UserPrincipal p,@PathVariable Long id){return service.technicianThread(p.getId(),id);}
    @PostMapping("/technician/repair-requests/{id}/messages")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public RepairMessageResponse technicianSend(@AuthenticationPrincipal UserPrincipal p,@PathVariable Long id,@Valid @RequestBody SendRepairMessageRequest input){return service.technicianSend(p.getId(),id,input);}
}