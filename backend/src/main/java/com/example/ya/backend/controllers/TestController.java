package com.example.ya.backend.controllers;

import com.example.ya.backend.dto.DeviceSummaryDto;
import com.example.ya.backend.dto.SendCommandRequest;
import com.example.ya.backend.services.glagol.GlagolService;
import com.example.ya.backend.services.quasar.QuasarApi;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TestController {

    private final QuasarApi quasarApi;
    private final GlagolService glagolService;

    public TestController(
            QuasarApi quasarApi,
            GlagolService glagolService) {
        this.quasarApi = quasarApi;
        this.glagolService = glagolService;
    }

    @PostMapping("/send")
    public ResponseEntity<Object> send(
            @RequestBody() SendCommandRequest request) throws Exception {
        return ResponseEntity.ok(glagolService.processCommand(request));
    }

    @GetMapping("/devices")
    public List<DeviceSummaryDto> getDevices() {
        return quasarApi.deviceList().devices().stream()
                .map(device -> new DeviceSummaryDto(device.id(), device.name()))
                .toList();
    }

    @GetMapping("/devices/station")
    public DeviceSummaryDto getDeviceStation() {
        var station = quasarApi.getStationDevice();
        return new DeviceSummaryDto(station.id(), station.name());
    }
}
