package com.example.ya.backend.services.glagol;

import java.io.ByteArrayInputStream;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509ExtendedTrustManager;

import tools.jackson.databind.ObjectMapper;

/// Локальное WebSocket-соединение со станцией по протоколу 'Глагол'
public final class GlagolClient implements AutoCloseable {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final System.Logger LOGGER = System.getLogger(GlagolClient.class.getName());

    private final String conversationToken;
    private final HttpClient http;
    private final WebSocket socket;

    public GlagolClient(
            URI endpoint,
            String conversationToken,
            String stationCertificate,
            Consumer<String> onMessage) throws Exception {
        if (!"wss".equalsIgnoreCase(endpoint.getScheme())) {
            throw new IllegalArgumentException("Адрес Глагола должен начинаться с wss://");
        }

        this.conversationToken = conversationToken;
        this.http = HttpClient.newBuilder()
                .sslContext(stationTlsContext(stationCertificate))
                .build();

        try {
            this.socket = http.newWebSocketBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .buildAsync(endpoint, new Listener(onMessage))
                    .get(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            http.shutdownNow();
            throw e;
        }
    }

    public void say(String text) {
        command("Повтори за мной " + text);
    }

    public void command(String text) {
        send(Map.of("command", "sendText", "text", text));
    }

    public void volume(double level) {
        if (!(level >= 0 && level <= 1)) {
            throw new IllegalArgumentException("Громкость должна быть в диапазоне от 0 до 1");
        }
        send(Map.of("command", "setVolume", "volume", level));
    }

    public void simple(String command) {
        send(Map.of("command", command));
    }

    private void send(Map<String, ?> payload) {
        var message = new Message(conversationToken, UUID.randomUUID().toString(), payload,
                System.currentTimeMillis());
        socket.sendText(MAPPER.writeValueAsString(message), true).orTimeout(10, TimeUnit.SECONDS).join();
    }

    @Override
    public void close() {
        try {
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "bye").orTimeout(3, TimeUnit.SECONDS)
                    .exceptionally(e -> null).join();
        } finally {
            socket.abort();
            http.close();
        }
    }

    private static SSLContext stationTlsContext(String certificate) throws GeneralSecurityException {
        if (certificate == null || certificate.isBlank()) {
            throw new CertificateException("У станции отсутствует TLS-сертификат");
        }

        String value = certificate.strip();
        byte[] encoded = value.startsWith("-----BEGIN CERTIFICATE-----")
                ? value.getBytes(StandardCharsets.US_ASCII)
                : Base64.getMimeDecoder().decode(value);
        var factory = CertificateFactory.getInstance("X.509");
        var expected = (X509Certificate) factory.generateCertificate(new ByteArrayInputStream(encoded));
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, new TrustManager[]{new StationTrustManager(expected)}, null);
        return context;
    }

    private record Message(String conversationToken, String id, Map<String, ?> payload, long sentTime) {
    }

    private static final class StationTrustManager extends X509ExtendedTrustManager {
        private final X509Certificate expected;

        private StationTrustManager(X509Certificate expected) {
            this.expected = expected;
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            if (chain == null || chain.length == 0 || !expected.equals(chain[0])) {
                throw new CertificateException("TLS-сертификат станции не совпадает с сертификатом из Quasar");
            }
            chain[0].checkValidity();
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType, Socket socket)
                throws CertificateException {
            checkServerTrusted(chain, authType);
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType, SSLEngine engine)
                throws CertificateException {
            checkServerTrusted(chain, authType);
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            throw new CertificateException("Клиентская аутентификация не используется");
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType, Socket socket)
                throws CertificateException {
            checkClientTrusted(chain, authType);
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType, SSLEngine engine)
                throws CertificateException {
            checkClientTrusted(chain, authType);
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[]{expected};
        }
    }

    private static final class Listener implements WebSocket.Listener {
        private final Consumer<String> onMessage;
        private final StringBuilder message = new StringBuilder();

        private Listener(Consumer<String> onMessage) {
            this.onMessage = onMessage;
        }

        @Override
        public CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
            message.append(data);
            if (last) {
                onMessage.accept(message.toString());
                message.setLength(0);
            }
            socket.request(1);
            return null;
        }

        @Override
        public void onError(WebSocket socket, Throwable error) {
            LOGGER.log(System.Logger.Level.WARNING, "Ошибка WebSocket Глагола", error);
        }
    }
}
