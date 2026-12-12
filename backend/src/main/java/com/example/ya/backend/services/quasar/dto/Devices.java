package com.example.ya.backend.services.quasar.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record Devices(String id, String platform, List<Object> tags,
                      @JsonProperty("activation_code") Integer activationCode,
                      @JsonProperty("activation_region") String activationRegion, ConfigDevice config, String name,
                      @JsonProperty("promocode_activated") Boolean promocodeActivated, Glagol glagol,
                      NetworkInfo networkInfo) {

    @Override
    public String toString() {
        var ips = networkInfo() != null && networkInfo().ipAddresses() != null
                ? String.join(",", networkInfo().ipAddresses())
                : "[]";

        return name() + "  deviceId=" + id() + "  platform=" + platform() + "  ip=" + ips;
    }
}
