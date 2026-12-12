package com.example.ya.backend.services.quasar;

import java.net.URI;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("quasar")
record QuasarProperties(URI baseUrl, String oauthToken) {
}
