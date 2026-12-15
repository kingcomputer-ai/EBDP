package com.ebdp.repair.entity.enums;

/**
 * Two supported ways a repair service is delivered.
 */
public enum ServiceMode {
    HOME_SERVICE("Home Service"),
    WORKSHOP_SERVICE("Workshop Service");

    private final String displayName;

    ServiceMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
