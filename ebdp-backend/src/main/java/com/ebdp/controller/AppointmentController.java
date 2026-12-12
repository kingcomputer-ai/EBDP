package com.ebdp.controller;

import com.ebdp.dto.AppointmentResponse;
import com.ebdp.security.UserPrincipal;
import com.ebdp.service.AppointmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AppointmentController {
    private final AppointmentService service;
    public AppointmentController(AppointmentService service) { this.service = service; }

    @GetMapping("/customer/appointments")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<AppointmentResponse> customer(@AuthenticationPrincipal UserPrincipal principal) {
        return service.forCustomer(principal.getId());
    }

    @GetMapping("/technician/appointments")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public List<AppointmentResponse> technician(@AuthenticationPrincipal UserPrincipal principal) {
        return service.forTechnician(principal.getId());
    }
}