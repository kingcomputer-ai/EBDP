package com.ebdp.controller;

import com.ebdp.dto.PlatformNotificationResponse;
import com.ebdp.security.UserPrincipal;
import com.ebdp.service.PlatformNotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class PlatformNotificationController {
    private final PlatformNotificationService service;
    public PlatformNotificationController(PlatformNotificationService service){this.service=service;}
    @GetMapping
    public List<PlatformNotificationResponse> mine(@AuthenticationPrincipal UserPrincipal p){return service.mine(p.getId());}
    @PutMapping("/{id}/read")
    public PlatformNotificationResponse markRead(@AuthenticationPrincipal UserPrincipal p,@PathVariable Long id){
        return service.markRead(p.getId(),id);
    }
}