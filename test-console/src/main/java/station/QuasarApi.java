package station;

import station.ydevice.dto.DeviceDto;
import station.ydevice.dto.Devices;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Облачное API Яндекса: список устройств и локальный токен «Глагола».
 */
final class QuasarApi {
    private static final String BASE = "https://quasar.yandex.net";

    private final HttpClient http = HttpClient.newHttpClient();
    private final String oauthToken;

    private static final ObjectMapper mapper = new ObjectMapper();

    QuasarApi(String oauthToken) {
        this.oauthToken = oauthToken;
    }

    /**
     * Список подключенных устройств
     */
    DeviceDto deviceList() throws Exception {
        String response = get(BASE + "/glagol/device_list");
        return mapper.readValue(response, DeviceDto.class);
    }

    Devices getStationDevice() throws Exception {
        var devices = this.deviceList();

        var search = devices
                .devices()
                .stream()
                .filter((x -> x.name().contains("Яндекс Станция")))
                .findFirst();

        if (search.isEmpty())
            throw new Exception("'Яндекс Станция' не найден среди устройств");

        return search.get();
    }

    /**
     * Короткоживущий токен для локального WebSocket.
     */
    String glagolToken(String deviceId, String platform) throws Exception {
        // Яндекс ограничивает частоту запросов (HTTP 429), поэтому токен кэшируем на 10 минут
        Path cache = Path.of(".glagol-token");

        try {
            if (Files.exists(cache)
                    && System.currentTimeMillis() - Files.getLastModifiedTime(cache).toMillis() < 600_000) {

                String cached = Files.readString(cache).trim();

                if (!cached.isEmpty()) {
                    return cached;
                }
            }
        } catch (java.io.IOException ignored) {
        }

        String fresh = requestGlagolToken(deviceId, platform);

        try {
            Files.writeString(cache, fresh);
        } catch (java.io.IOException ignored) {
        }

        return fresh;
    }

    private String requestGlagolToken(String deviceId, String platform) throws Exception {
        String url = BASE + "/glagol/token?device_id=" + enc(deviceId) + "&platform=" + enc(platform);
        String body = get(url);
        String token = Json.stringField(body, "token");

        if (token == null) {
            throw new IllegalStateException("Токен не получен, ответ: " + body);
        }

        return token;
    }

    private String get(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Authorization", "Oauth " + oauthToken)
                .GET().build();

        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() != 200) {
            throw new IllegalStateException("HTTP " + resp.statusCode() + ": " + resp.body());
        }

        return resp.body();
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
