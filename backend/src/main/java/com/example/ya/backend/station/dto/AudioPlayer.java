package com.example.ya.backend.station.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AudioPlayer(@JsonProperty("music_quality") String musicQuality) {
}
