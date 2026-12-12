package com.example.ya.backend.services.quasar;

import com.example.ya.backend.services.quasar.dto.DeviceDto;
import com.example.ya.backend.services.quasar.dto.Devices;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Облачное API Яндекса: список устройств и локальный токен «Глагола».
 */
public final class QuasarApi {
    private final RestClient http;

    public QuasarApi(RestClient http) {
        this.http = http;
    }

    /// Список подключенных устройств
    public DeviceDto deviceList() {
        return http.get()
                .uri("/glagol/device_list")
                .retrieve()
                .requiredBody(DeviceDto.class);
    }

    /// Станция среди списка подключенных устройств
    public Devices getStationDevice() throws Exception {
        var devices = this.deviceList();

        var search = devices
                .devices()
                .stream()
                .filter((x -> x.name().contains("Яндекс Станция")))
                .findFirst();

        if (search.isEmpty())
            throw new Exception("'Яндекс Станция' не найден среди устройств");

        return search.get();
    }

    /// Короткоживущий токен для локального WebSocket
    public String glagolToken(String deviceId, String platform) {
        // Яндекс ограничивает частоту запросов (HTTP 429), поэтому токен кэшируем на 10 минут
        Path cache = Path.of(".glagol-token");

        try {
            if (Files.exists(cache)
                    && System.currentTimeMillis() - Files.getLastModifiedTime(cache).toMillis() < 600_000) {

                String cached = Files.readString(cache).trim();

                if (!cached.isEmpty()) {
                    return cached;
                }
            }
        } catch (java.io.IOException ignored) {
        }

        String fresh = requestGlagolToken(deviceId, platform);

        try {
            Files.writeString(cache, fresh);
        } catch (java.io.IOException ignored) {
        }

        return fresh;
    }

    /// Запрос короткоживущего токена для локального WebSocket
    private String requestGlagolToken(String deviceId, String platform) {
        var token = http.get()
                .uri("/glagol/token?device_id={deviceId}&platform={platform}", deviceId, platform)
                .retrieve()
                .requiredBody(JsonNode.class)
                .path("token");

        if (!token.isString()) {
            throw new IllegalStateException("В ответе Quasar отсутствует строковый токен Glagol");
        }

        return token.stringValue();
    }
}
