package ru.greendrop.lead;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import org.springframework.stereotype.Component;
import ru.greendrop.config.TelegramProperties;

/** Отправляет сообщения через Telegram Bot API. Адрес запроса содержит токен, поэтому в логи он не попадает. */
@Component
public class TelegramClient {
    private final TelegramProperties props;
    private final ObjectMapper json;
    private final HttpClient http;

    public TelegramClient(TelegramProperties props, ObjectMapper json) {
        this.props = props;
        this.json = json;
        HttpClient.Builder builder = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10));
        if (props.hasProxy()) {
            builder.proxy(ProxySelector.of(new InetSocketAddress(props.proxyHost(), props.proxyPort())));
            if (props.proxyUser() != null && !props.proxyUser().isBlank()) {
                builder.authenticator(new Authenticator() {
                    @Override protected PasswordAuthentication getPasswordAuthentication() {
                        return getRequestingScheme() != null && getRequestorType() == RequestorType.PROXY
                                ? new PasswordAuthentication(props.proxyUser(), props.proxyPassword().toCharArray())
                                : null;
                    }
                });
            }
        }
        http = builder.build();
    }

    public boolean configured() { return props.configured(); }

    public void send(String text) throws TelegramException {
        try {
            String body = json.writeValueAsString(Map.of(
                    "chat_id", props.chatId(), "text", text, "disable_web_page_preview", true));
            HttpRequest request = HttpRequest.newBuilder(URI.create(props.apiUrl() + "/bot" + props.botToken() + "/sendMessage"))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new TelegramException("Telegram ответил " + response.statusCode() + ": " + description(response.body()));
            }
        } catch (IOException e) {
            String reason = String.valueOf(e.getMessage()).replace(props.botToken(), "***"); // токен не должен попасть в лог
            throw new TelegramException("Нет связи с Telegram: " + e.getClass().getSimpleName() + ": " + reason);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TelegramException("Отправка прервана");
        }
    }

    private String description(String body) {
        try {
            JsonNode node = json.readTree(body);
            return node.path("description").asText("без описания");
        } catch (IOException e) {
            return "без описания";
        }
    }

    public static class TelegramException extends Exception {
        public TelegramException(String message) { super(message); }
    }
}
