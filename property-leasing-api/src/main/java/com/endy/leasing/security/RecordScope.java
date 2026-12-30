package com.endy.leasing.security;

/** Record-level scope (data dictionary section 4): AGENT users only see their own leases and payments. */
public final class RecordScope {

    private RecordScope() {}

    /** 0 means no restriction. Otherwise only rows of this agent; -1 is an AGENT user with no linked agent (sees nothing). */
    public static long agentScope(AuthUser user) {
        if (user.roles().contains("ADMIN") || user.roles().contains("MANAGER") || !user.roles().contains("AGENT")) {
            return 0L;
        }
        return user.agentId() == null ? -1L : user.agentId();
    }
}
