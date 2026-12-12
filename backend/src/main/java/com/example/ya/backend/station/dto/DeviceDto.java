package com.example.ya.backend.station.dto;

import java.util.List;

public record DeviceDto(String status, List<Devices> devices) {
}

