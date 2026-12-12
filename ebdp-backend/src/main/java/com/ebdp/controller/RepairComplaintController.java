package com.ebdp.controller;

import com.ebdp.dto.*;
import com.ebdp.security.UserPrincipal;
import com.ebdp.service.RepairComplaintService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RepairComplaintController {
    private final RepairComplaintService service;
    public RepairComplaintController(RepairComplaintService service){this.service=service;}

    @PostMapping("/customer/repair-requests/{requestId}/complaints")
    @PreAuthorize("hasRole('CUSTOMER')")
    public RepairComplaintResponse create(@AuthenticationPrincipal UserPrincipal p,@PathVariable Long requestId,
            @Valid @RequestBody CreateRepairComplaintRequest input){return service.create(p.getId(),requestId,input);}

    @GetMapping("/customer/complaints")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<RepairComplaintResponse> mine(@AuthenticationPrincipal UserPrincipal p){return service.mine(p.getId());}

    @GetMapping("/admin/complaints")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RepairComplaintResponse> all(){return service.all();}

    @PutMapping("/admin/complaints/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RepairComplaintResponse update(@PathVariable Long id,@Valid @RequestBody UpdateComplaintRequest input){return service.update(id,input);}
}