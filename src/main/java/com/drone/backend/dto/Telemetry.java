package com.drone.backend.dto;

public record Telemetry(
        double ts,
        String msg_type,
        String sysid,
        GPS gps,
        Battery battery
) {}

