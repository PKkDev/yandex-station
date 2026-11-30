package station;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.databind.ObjectMapper;
import lombok.With;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@With
@JsonIgnoreProperties(ignoreUnknown = true) // лишние поля в файле не считаем ошибкой
public record Config(
        String oauthToken,
        String stationIp,
        String deviceId,
        String platform,
        String command,
        String argument) {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static Config load() {
        try {
            Path settings = Path.of("appsettings.json");

            if (!Files.exists(settings)) {
                throw new RuntimeException("appsettings.json not founded");
            }

            var config = mapper.readValue(settings.toFile(), Config.class);

            checkRequire(config.command, "command");

            if (Objects.equals("devices", config.command)) {
                checkRequire(config.oauthToken, "oauthToken");
            } else {
                checkRequire(config.oauthToken, "oauthToken");
                checkRequire(config.stationIp, "stationIp");
                checkRequire(config.deviceId, "deviceId");
                checkRequire(config.platform, "platform");

                if (List.of("say", "cmd", "volume").contains(config.command)) {
                    checkRequire(config.argument, "argument");
                }
            }

            return config;
        } catch (Exception e) {
            System.out.println("Config load error: " + e.getMessage());
            throw e;
        }
    }

    public static void checkRequire(String value, String name) {
        checkRequire(value, name, "Config");
    }

    public static void checkRequire(String value, String name, String entity) {
        if (value == null)
            throw new IllegalStateException("In " + entity + " model field \"" + name + "\" is NULL");
    }
}
