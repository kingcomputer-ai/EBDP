package com.ebdp.repair.entity.enums;

/**
 * System user roles for role-based access control.
 * OWNER is retained for legacy business-owner accounts and is distinct from
 * PLATFORM_OWNER, which alone can access platform-wide administration.
 */
public enum RoleName {
    CUSTOMER,
    TECHNICIAN,
    ADMIN,
    OWNER,
    PLATFORM_OWNER
}
