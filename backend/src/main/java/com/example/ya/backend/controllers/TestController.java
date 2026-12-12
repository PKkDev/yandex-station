package com.example.ya.backend.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController {

    @PostMapping("/send")
    public ResponseEntity hello(
            @RequestBody() SendCommandRequest request) {
        return ResponseEntity.ok().build();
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
