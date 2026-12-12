package com.example.ya.backend.services.quasar.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record NetworkInfo(@JsonProperty("external_port") Integer externalPort,
                          @JsonProperty("ip_addresses") List<String> ipAddresses,
                          @JsonProperty("mac_addresses") List<String> macAddresses, Integer ts,
                          @JsonProperty("wifi_ssid") String wifiSsid) {
}
