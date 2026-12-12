package com.example.ya.backend.services.glagol;

import com.example.ya.backend.dto.CommandType;
import com.example.ya.backend.dto.SendCommandRequest;
import com.example.ya.backend.services.quasar.QuasarApi;
import org.springframework.stereotype.Service;

@Service
public final class GlagolService {
    private final QuasarApi quasarApi;

    public GlagolService(QuasarApi quasarApi) {
        this.quasarApi = quasarApi;
    }

    public Object processCommand(SendCommandRequest request) {
        if (request.command().equals(CommandType.DEVICES)) {
            return quasarApi.deviceList();
        }

        var station = quasarApi.getStationDevice();

        return null;
    }
}
