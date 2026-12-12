package com.ebdp.controller;

import com.ebdp.dto.CreateRepairRequest;
import com.ebdp.dto.RepairRequestResponse;
import com.ebdp.security.UserPrincipal;
import com.ebdp.service.RepairRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer/repair-requests")
@PreAuthorize("hasRole('CUSTOMER')")
public class RepairRequestController {

    private final RepairRequestService repairRequestService;

    public RepairRequestController(RepairRequestService repairRequestService) {
        this.repairRequestService = repairRequestService;
    }

    @PostMapping
    public ResponseEntity<?> create(
            @Valid @RequestBody CreateRepairRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            RepairRequestResponse created = repairRequestService.create(principal.getId(), request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", ex.getMessage()));
        }
    }

    @PostMapping("/{requestId}/estimate-response")
    public ResponseEntity<?> respondToEstimate(
            @PathVariable Long requestId,
            @RequestBody Map<String, Boolean> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            Boolean accepted = body.get("accepted");
            if (accepted == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "The accepted field is required."));
            }
            return ResponseEntity.ok(repairRequestService.respondToEstimate(
                    principal.getId(), requestId, accepted));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", ex.getMessage()));
        }
    }


    @PostMapping("/{requestId}/cancel")
    public ResponseEntity<?> cancel(
            @PathVariable Long requestId,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            return ResponseEntity.ok(repairRequestService.cancelByCustomer(principal.getId(), requestId));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", ex.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<RepairRequestResponse>> getMine(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(repairRequestService.findMine(principal.getId()));
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<?> getMineById(
            @PathVariable Long requestId,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            return ResponseEntity.ok(repairRequestService.findMineById(principal.getId(), requestId));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", ex.getMessage()));
        }
    }
}
