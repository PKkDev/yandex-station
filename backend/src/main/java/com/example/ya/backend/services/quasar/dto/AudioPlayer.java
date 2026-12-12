package com.example.ya.backend.services.quasar.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AudioPlayer(@JsonProperty("music_quality") String musicQuality) {
}
