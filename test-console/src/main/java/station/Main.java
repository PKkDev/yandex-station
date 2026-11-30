package station;


import java.util.function.Consumer;

import static station.Config.checkRequire;

public final class Main {

    static void main(String[] args) throws Exception {
        Config cfg = Config.load();

        cfg = cfg.withCommand("status");
        //cfg = cfg.withCommand("devices");

        //cfg = cfg.withStationIp("192.168.50.114");

        cfg = cfg.withCommand("say")
                .withArgument("Вика, пора принимать лекарства, они на столе, перед тобой");

        QuasarApi api = new QuasarApi(cfg.oauthToken());

        System.out.println("Обновление информации о станции - старт");
        var station = api.getStationDevice();

        System.out.println("Станция %s".formatted(station));
        checkRequire("ipAddresses", station.networkInfo().ipAddresses().getFirst());
        checkRequire("id", station.id());
        cfg = cfg
                .withStationIp(station.networkInfo().ipAddresses().getFirst())
                .withDeviceId(station.id());

        System.out.println("Обновление информации о станции - завершено");

        if (cfg.command().equals("devices")) {
            for (var device : api.deviceList().devices()) {
                System.out.println(device);
            }

            return;
        }

        String token = api.glagolToken(cfg.deviceId(), cfg.platform());
        System.out.println("Токен получен: " + token);

        String ip = cfg.stationIp();

        boolean status = cfg.command().equals("status");
        Consumer<String> onMessage = status ? m -> System.out.println(m) : m -> System.out.println(m);

        try (GlagolClient c = new GlagolClient(ip, token, onMessage)) {
            switch (cfg.command()) {

                // devices -> список устройств (device_id, platform)
                case "devices" -> {
                    for (var device : api.deviceList().devices()) {
                        System.out.println(device);
                    }
                }

                // say "<текст>" -> озвучить текст
                case "say" -> c.say(cfg.argument());

                // cmd "<команда>" -> выполнить как голосовую команду Алисе
                case "cmd" -> c.command(cfg.argument());

                // volume <0..1> -> громкость
                case "volume" -> c.volume(Double.parseDouble(cfg.argument()));

                // play | stop | next | prev
                case "play", "stop", "next", "prev" -> c.simple(cfg.command());

                // status -> показывать состояние станции 5 секунд
                case "status" -> c.simple("ping");
                default -> {
                    return;
                }
            }

            GlagolClient.pause(status ? 5000 : 1000); // дать сообщению уйти / собрать состояние
        }
    }
}
