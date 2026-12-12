package com.example.ya.backend.components;

import java.io.IOException;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.open-swagger", havingValue = "true")
public class SwaggerBrowser {

    @EventListener(ApplicationReadyEvent.class)
    public void open() {
        try {
            new ProcessBuilder(
                    "powershell.exe", "-NoProfile", "-Command",
                    "Start-Process -FilePath 'chrome.exe' -ArgumentList '--new-window', 'http://localhost:8081/swagger-ui.html'"
            ).start();

        } catch (IOException e) {
            System.getLogger(SwaggerBrowser.class.getName())
                    .log(System.Logger.Level.WARNING, "Не удалось открыть Swagger UI", e);
        }
    }
}