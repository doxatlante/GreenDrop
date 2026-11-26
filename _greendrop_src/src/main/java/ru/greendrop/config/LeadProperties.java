package ru.greendrop.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("leads")
public record LeadProperties(Duration dispatchInterval, int retentionDays, int perIpLimit,
                             int globalLimit, Duration limitWindow) { }
