package com.example.ya.backend.services.quasar.dto;

import java.util.List;

public record DeviceDto(String status, List<Devices> devices) {
}

