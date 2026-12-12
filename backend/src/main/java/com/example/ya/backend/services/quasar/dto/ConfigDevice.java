package com.example.ya.backend.services.quasar.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ConfigDevice(@JsonProperty("audio_player") AudioPlayer audioPlayer, DndMode dndMode, Equalizer equalizer,
                           IntonationSpotting intonationSpotting, Led led, String locale, Location location,
                           String name,
                           Standby standby) {
}
