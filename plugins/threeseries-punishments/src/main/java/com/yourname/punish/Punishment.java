package com.yourname.punish;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.UUID;

public class Punishment {
    public enum Type { BAN, MUTE, WARN, KICK }

    private final long id;
    private final UUID target;
    private final @Nullable UUID issuer;
    private final Type type;
    private final String reason;
    private final long issuedAt;
    private final long expiresAt; // 0 = permanent
    private boolean active;

    public Punishment(long id, UUID target, @Nullable UUID issuer, Type type, String reason,
                      long issuedAt, long expiresAt, boolean active) {
        this.id = id; this.target = target; this.issuer = issuer; this.type = type;
        this.reason = reason; this.issuedAt = issuedAt; this.expiresAt = expiresAt; this.active = active;
    }

    public long getId() { return id; }
    public @NotNull UUID getTarget() { return target; }
    public @Nullable UUID getIssuer() { return issuer; }
    public @NotNull Type getType() { return type; }
    public @NotNull String getReason() { return reason; }
    public long getIssuedAt() { return issuedAt; }
    public long getExpiresAt() { return expiresAt; }
    public boolean isPermanent() { return expiresAt == 0; }
    public boolean isExpired() { return !isPermanent() && System.currentTimeMillis() > expiresAt; }
    public boolean isActive() { return active && !isExpired(); }
    public void setActive(boolean active) { this.active = active; }
}
