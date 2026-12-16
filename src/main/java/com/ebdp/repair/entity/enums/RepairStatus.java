package com.ebdp.repair.entity.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Repair request lifecycle states and permitted state transitions.
 * Normal path: PENDING -> ACCEPTED -> ESTIMATE_SENT -> CUSTOMER_CONFIRMED -> IN_PROGRESS -> COMPLETED.
 */
public enum RepairStatus {
    PENDING("Pending", "bg-warning text-dark"),
    ACCEPTED("Accepted", "bg-info text-dark"),
    ESTIMATE_SENT("Estimate Sent", "bg-primary"),
    CUSTOMER_CONFIRMED("Customer Confirmed", "bg-indigo"),
    IN_PROGRESS("In Progress", "bg-teal"),
    COMPLETED("Completed", "bg-success"),
    CANCELLED("Cancelled", "bg-secondary"),
    REJECTED("Rejected", "bg-danger");

    private final String displayName;
    private final String badgeClass;

    RepairStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    /**
     * Checks if moving from this status to the next status is allowed by business rules.
     */
    public boolean canTransitionTo(RepairStatus next) {
        if (next == null) {
            return false;
        }
        return allowedNextStatuses().contains(next);
    }

    /**
     * Returns all valid next states from the current state.
     */
    public Set<RepairStatus> allowedNextStatuses() {
        return switch (this) {
            case PENDING -> EnumSet.of(ACCEPTED, REJECTED, CANCELLED);
            case ACCEPTED -> EnumSet.of(ESTIMATE_SENT, CANCELLED);
            case ESTIMATE_SENT -> EnumSet.of(CUSTOMER_CONFIRMED, ACCEPTED, CANCELLED);
            case CUSTOMER_CONFIRMED -> EnumSet.of(IN_PROGRESS, CANCELLED);
            case IN_PROGRESS -> EnumSet.of(COMPLETED);
            case COMPLETED, CANCELLED, REJECTED -> EnumSet.noneOf(RepairStatus.class);
        };
    }

    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED || this == REJECTED;
    }
}
