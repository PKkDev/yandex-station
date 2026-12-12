package com.example.ya.backend.services.quasar.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record Equalizer(@JsonProperty("active_preset_id") String activePresetId, List<Bands> bands,
                        @JsonProperty("custom_preset_bands") List<Integer> customPresetBands, Boolean enabled,
                        Modes modes,
                        Boolean smartEnabled) {
}
