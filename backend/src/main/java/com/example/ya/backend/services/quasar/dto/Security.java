package com.example.ya.backend.services.quasar.dto;

import com.fasterxml.jackson.annotation.*;

public record Security(@JsonProperty("server_certificate") String serverCertificate,
                       @JsonProperty("server_private_key") String serverPrivateKey) {
}
