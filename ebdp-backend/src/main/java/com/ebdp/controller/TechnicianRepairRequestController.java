package com.ebdp.controller;

import com.ebdp.dto.RepairEstimateRequest;
import com.ebdp.dto.RepairRequestResponse;
import com.ebdp.security.UserPrincipal;
import com.ebdp.service.TechnicianRepairRequestService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/technician/repair-requests")
@PreAuthorize("hasRole('TECHNICIAN')")
public class TechnicianRepairRequestController {
    private final TechnicianRepairRequestService service;

    public TechnicianRepairRequestController(TechnicianRepairRequestService service) {
        this.service = service;
    }

    @GetMapping("/available")
    public ResponseEntity<List<RepairRequestResponse>> available(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(service.availableRequests(principal.getId()));
    }

    @GetMapping("/assigned")
    public ResponseEntity<List<RepairRequestResponse>> assigned(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(service.assignedRequests(principal.getId()));
    }

    @PostMapping("/{requestId}/accept")
    public ResponseEntity<?> accept(@PathVariable Long requestId,
                                    @AuthenticationPrincipal UserPrincipal principal) {
        try {
            return ResponseEntity.ok(service.accept(principal.getId(), requestId));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", ex.getMessage()));
        }
    }

    @PostMapping("/{requestId}/reject")
    public ResponseEntity<?> reject(@PathVariable Long requestId,
                                    @AuthenticationPrincipal UserPrincipal principal) {
        try {
            return ResponseEntity.ok(service.reject(principal.getId(), requestId));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", ex.getMessage()));
        }
    }

    @PostMapping("/{requestId}/start")
    public ResponseEntity<?> start(@PathVariable Long requestId,
                                   @AuthenticationPrincipal UserPrincipal principal) {
        try {
            return ResponseEntity.ok(service.startWork(principal.getId(), requestId));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", ex.getMessage()));
        }
    }

    @PostMapping("/{requestId}/complete")
    public ResponseEntity<?> complete(@PathVariable Long requestId,
                                      @AuthenticationPrincipal UserPrincipal principal) {
        try {
            return ResponseEntity.ok(service.completeWork(principal.getId(), requestId));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", ex.getMessage()));
        }
    }

    @PostMapping("/{requestId}/estimate")
    public ResponseEntity<?> estimate(@PathVariable Long requestId,
                                       @Valid @RequestBody RepairEstimateRequest input,
                                       @AuthenticationPrincipal UserPrincipal principal) {
        try {
            return ResponseEntity.ok(service.sendEstimate(principal.getId(), requestId, input));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", ex.getMessage()));
        }
    }
}
