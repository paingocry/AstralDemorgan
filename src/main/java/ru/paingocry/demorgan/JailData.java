package ru.paingocry.demorgan;

import java.util.UUID;

public class JailData {

    private final UUID uuid;
    private final String admin;
    private final String reason;
    private long remainingTime;

    public JailData(UUID uuid, String admin, String reason, long remainingTime) {
        this.uuid = uuid;
        this.admin = admin;
        this.reason = reason;
        this.remainingTime = remainingTime;
    }

    public void tick() {
        remainingTime--;
    }

    public long getRemainingTime() {
        return remainingTime;
    }

    public String getAdmin() {
        return admin;
    }

    public String getReason() {
        return reason;
    }

    public UUID getUuid() {
        return uuid;
    }
}