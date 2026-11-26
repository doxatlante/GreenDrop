package ru.greendrop.lead;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.greendrop.config.LeadProperties;

/** Отправляет сохранённые заявки в бота и повторяет попытки, пока Telegram недоступен. */
@Component
public class LeadDispatcher {
    private static final Logger log = LoggerFactory.getLogger(LeadDispatcher.class);

    private final LeadRepository leads;
    private final TelegramClient telegram;
    private final LeadProperties props;

    public LeadDispatcher(LeadRepository leads, TelegramClient telegram, LeadProperties props) {
        this.leads = leads;
        this.telegram = telegram;
        this.props = props;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warnIfNotConfigured() {
        if (!telegram.configured()) {
            log.warn("TELEGRAM_BOT_TOKEN или TELEGRAM_CHAT_ID не заданы: заявки сохраняются на сервере, но в бота не уходят");
        }
    }

    @Scheduled(fixedDelayString = "${leads.dispatch-interval}")
    public void dispatch() {
        if (!telegram.configured()) return;
        Instant now = Instant.now();
        List<Lead> pending = leads.findTop20ByDeliveredAtIsNullAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(now);
        for (Lead lead : pending) {
            try {
                telegram.send(LeadMessage.format(lead));
                lead.markDelivered(Instant.now());
                leads.save(lead);
                log.info("Заявка {} доставлена в бота", lead.getId());
            } catch (TelegramClient.TelegramException e) {
                lead.markFailed(Instant.now());
                leads.save(lead);
                log.warn("Заявка {} не доставлена, попытка {}: {}", lead.getId(), lead.getAttempts(), e.getMessage());
                return; // Telegram недоступен: остальные заявки подождут следующего цикла.
            }
        }
    }

    @Scheduled(cron = "0 0 4 * * *", zone = "Europe/Moscow")
    @Transactional
    public void removeOld() {
        long removed = leads.deleteByDeliveredAtBefore(Instant.now().minus(Duration.ofDays(props.retentionDays())));
        if (removed > 0) log.info("Удалено старых заявок: {}", removed);
    }
}
