package com.example.ya.backend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/hello")
    public GreetingResponse hello(
            @RequestParam(defaultValue = "мир") String name) {
        return new GreetingResponse("Привет, " + name + "!");
    }

    public record GreetingResponse(String message) {
    }
}
