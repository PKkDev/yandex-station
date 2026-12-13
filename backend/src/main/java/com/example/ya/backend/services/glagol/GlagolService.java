package com.example.ya.backend.services.glagol;

import com.example.ya.backend.dto.CommandType;
import com.example.ya.backend.dto.SendCommandRequest;
import com.example.ya.backend.services.quasar.QuasarApi;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Locale;
import java.util.function.Consumer;

@Service
public final class GlagolService {
    private final QuasarApi quasarApi;

    public GlagolService(QuasarApi quasarApi) {
        this.quasarApi = quasarApi;
    }

    public Object processCommand(SendCommandRequest request) throws Exception {

        // devices -> список устройств (device_id, platform)
        if (request.command().equals(CommandType.DEVICES)) {
            return quasarApi.deviceList();
        }

        var station = quasarApi.getStationDevice();

        URI ip = URI.create("wss://" + station.networkInfo().ipAddresses().getFirst()+ ":1961xxx");
        String token = quasarApi.glagolToken(station.id(), station.platform());
        String certificate = station.glagol().security().serverCertificate();

        boolean status = request.command().equals(CommandType.STATUS);
        Consumer<String> onMessage = status ? m -> System.out.println(m) : m -> System.out.println(m);
        try (GlagolClient c = new GlagolClient(ip, token, certificate, onMessage)) {
            switch (request.command()) {
                // say "<текст>" -> озвучить текст
                case SAY -> c.say(request.arguments());
                // cmd "<команда>" -> выполнить как голосовую команду Алисе
                case CMD -> c.command(request.arguments());
                // volume <0..1> -> громкость
                case VOLUME -> c.volume(Double.parseDouble(request.arguments()));
                // play | stop | next | prev
                case PLAY, STOP, NEXT, PREV -> c.simple(request.command().name().toLowerCase(Locale.ROOT));
                // status -> показывать состояние станции 5 секунд
                case STATUS -> c.simple("ping");
                default -> {
                    throw new Exception("Unknown comamnd");
                }
            }
        }

        return null;
    }
}
