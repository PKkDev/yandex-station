package com.example.ya.backend.dto;

import com.example.ya.backend.controllers.TestController;

public record SendCommandRequest(
        CommandType command,
        String arguments) {
}

