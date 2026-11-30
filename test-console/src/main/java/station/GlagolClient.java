package station;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.security.cert.X509Certificate;
import java.util.UUID;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

/**
 * Локальный клиент протокола «Глагол»: wss://IP:1961.
 */
final class GlagolClient implements AutoCloseable {
    private final String conversationToken;
    private final HttpClient client;
    private final WebSocket ws;

    GlagolClient(String ip, String conversationToken, Consumer<String> onMessage) throws Exception {
        this.conversationToken = conversationToken;
        // У станции самоподписанный сертификат: доверяем ему только в локальной сети.
        //System.setProperty("jdk.internal.httpclient.disableHostnameVerification", "true");

        javax.net.ssl.SSLParameters params = new javax.net.ssl.SSLParameters();
        params.setEndpointIdentificationAlgorithm(""); // без проверки имени хоста (у станции CN=localhost)

        this.client = HttpClient.newBuilder().sslContext(trustAll()).sslParameters(params).build();

        try {
            this.ws = client.newWebSocketBuilder()
                    .buildAsync(URI.create("wss://" + ip + ":1961"), new Listener(onMessage))
                    .get(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            client.close();
            throw e;
        }
    }

    /**
     * Озвучить текст (станция «повторяет за мной»).
     */
    void say(String text) {
        send("{\"command\":\"sendText\",\"text\":" + Json.quote("Повтори за мной " + text) + "}");
    }

    /**
     * Выполнить как голосовую команду Алисе.
     */
    void command(String text) {
        send("{\"command\":\"sendText\",\"text\":" + Json.quote(text) + "}");
    }

    void volume(double level) {
        send("{\"command\":\"setVolume\",\"volume\":" + level + "}");
    }

    /**
     * play | stop | next | prev | ping
     */
    void simple(String command) {
        send("{\"command\":" + Json.quote(command) + "}");
    }

    private void send(String payload) {
        String msg = "{\"conversationToken\":" + Json.quote(conversationToken)
                + ",\"id\":" + Json.quote(UUID.randomUUID().toString())
                + ",\"payload\":" + payload
                + ",\"sentTime\":" + System.currentTimeMillis() + "}";
        ws.sendText(msg, true).join();
    }

    @Override
    public void close() {
        try {
            ws.sendClose(WebSocket.NORMAL_CLOSURE, "bye").orTimeout(3, TimeUnit.SECONDS)
                    .exceptionally(e -> null).join();
        } finally {
            client.close();
        }
    }

    private static SSLContext trustAll() throws Exception {
        // X509ExtendedTrustManager: JDK не добавляет свою проверку имени хоста/цепочки
        TrustManager tm = new javax.net.ssl.X509ExtendedTrustManager() {
            public void checkClientTrusted(X509Certificate[] c, String a) {
            }

            public void checkServerTrusted(X509Certificate[] c, String a) {
            }

            public void checkClientTrusted(X509Certificate[] c, String a, java.net.Socket s) {
            }

            public void checkServerTrusted(X509Certificate[] c, String a, java.net.Socket s) {
            }

            public void checkClientTrusted(X509Certificate[] c, String a, javax.net.ssl.SSLEngine e) {
            }

            public void checkServerTrusted(X509Certificate[] c, String a, javax.net.ssl.SSLEngine e) {
            }

            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[0];
            }
        };
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(null, new TrustManager[]{tm}, null);
        return ctx;
    }

    private static final class Listener implements WebSocket.Listener {
        private final Consumer<String> onMessage;
        private final StringBuilder buf = new StringBuilder();

        Listener(Consumer<String> onMessage) {
            this.onMessage = onMessage;
        }

        @Override
        public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
            buf.append(data);
            if (last) {
                onMessage.accept(buf.toString());
                buf.setLength(0);
            }
            ws.request(1);
            return null;
        }

        @Override
        public void onError(WebSocket ws, Throwable error) {
            System.err.println("Ошибка WebSocket: " + error);
        }
    }

    static void pause(long ms) throws InterruptedException {
        new CountDownLatch(1).await(ms, TimeUnit.MILLISECONDS);
    }
}
