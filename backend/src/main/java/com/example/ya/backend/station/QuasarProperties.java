package com.example.ya.backend.station;

import java.net.URI;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("quasar")
record QuasarProperties(URI baseUrl, String oauthToken) {
}
