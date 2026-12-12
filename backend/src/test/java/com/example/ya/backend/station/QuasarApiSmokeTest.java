package com.example.ya.backend.station;

import com.example.ya.backend.services.quasar.QuasarApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@EnabledIfEnvironmentVariable(named = "RUN_QUASAR_SMOKE", matches = "true")
class QuasarApiSmokeTest {
    @Test
    void loadsDeviceList() {
        var environment = new StandardEnvironment();
        environment.setActiveProfiles("dev");
        ConfigDataEnvironmentPostProcessor.applyTo(environment);

        String oauthToken = environment.getProperty("quasar.oauth-token");
        if (oauthToken == null || oauthToken.isBlank()) {
            throw new IllegalStateException(
                    "Укажи quasar.oauth-token в config/application-dev.yaml и запусти тест из папки backend");
        }

        RestClient http = RestClient.builder()
                .baseUrl(environment.getRequiredProperty("quasar.base-url"))
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Oauth " + oauthToken)
                .build();

        var devices = new QuasarApi(http).deviceList().devices();
        assertNotNull(devices, "В ответе Quasar отсутствует список устройств");
        devices.forEach(System.out::println);
    }
}
