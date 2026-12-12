package com.example.ya.backend.services.quasar;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(QuasarProperties.class)
class QuasarConfiguration {
    @Bean
    QuasarApi quasarApi(RestClient.Builder builder, QuasarProperties properties) {
        RestClient http = builder
                .baseUrl(properties.baseUrl().toString())
                .requestInterceptor((request, body, execution) -> {
                    String token = properties.oauthToken();
                    Assert.state(StringUtils.hasText(token), "Задай quasar.oauth-token в локальной конфигурации бэкенда");
                    request.getHeaders().set(HttpHeaders.AUTHORIZATION, "Oauth " + token);
                    return execution.execute(request, body);
                })
                .build();

        return new QuasarApi(http);
    }
}
