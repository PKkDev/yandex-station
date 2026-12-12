package com.example.ya.backend.station.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Led(@JsonProperty("time_visualization") TimeVisualization timeVisualization) {
}
