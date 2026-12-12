package com.example.ya.backend.controllers;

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

    public TestController(QuasarApi quasarApi) {
        this.quasarApi = quasarApi;
    }

    @PostMapping("/send")
    public ResponseEntity<Object> send(
            @RequestBody() SendCommandRequest request) {
        return ResponseEntity.ok().build();
    }

    @GetMapping("/devices")
    public List<DeviceSummary> getDevices() {
        return quasarApi.deviceList().devices().stream()
                .map(device -> new DeviceSummary(device.id(), device.name()))
                .toList();
    }

    @GetMapping("/devices/station")
    public DeviceSummary getDeviceStation() throws Exception {
        var station = quasarApi.getStationDevice();
        return new DeviceSummary(station.id(), station.name());
    }


    public record DeviceSummary(String id, String name) {
    }

    public record SendCommandRequest(
            CommandType command,
            String arguments) {
    }

    public enum CommandType {
        DEVICES,
        SAY,
        CMD,
        VOLUME,
        PLAY,
        STOP,
        NEXT,
        PREV,
        STATUS
    }
}
