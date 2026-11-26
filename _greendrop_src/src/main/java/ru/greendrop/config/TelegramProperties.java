package ru.greendrop.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("telegram")
public record TelegramProperties(String botToken, String chatId, String apiUrl,
                                 String proxyHost, int proxyPort, String proxyUser, String proxyPassword) {
    public boolean configured() {
        return botToken != null && !botToken.isBlank() && chatId != null && !chatId.isBlank();
    }
    public boolean hasProxy() { return proxyHost != null && !proxyHost.isBlank() && proxyPort > 0; }

    /** Токен нельзя показывать в логах, поэтому скрываем его и в toString. */
    @Override public String toString() {
        return "TelegramProperties[configured=" + configured() + ", proxy=" + hasProxy() + "]";
    }
}
