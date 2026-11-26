package ru.greendrop.lead;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Текст сообщения для бота. Отправляется без разметки, поэтому текст посетителя не может её сломать. */
public final class LeadMessage {
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.of("Europe/Moscow"));

    private LeadMessage() { }

    public static String format(Lead l) {
        StringBuilder s = new StringBuilder("Новая заявка с сайта GreenDrop\n\n");
        s.append("Имя: ").append(l.getName()).append('\n');
        s.append("Телефон: ").append(PhoneFormat.display(l.getPhone())).append('\n');
        s.append("Как связаться: ").append(l.getContactMethod()).append("\n\n");
        s.append("Услуга: ").append(l.getService()).append('\n');
        if (l.getArea() != null) s.append("Площадь: ").append(sotki(l.getArea())).append('\n');
        if (l.getCompany() != null) s.append("Компания: ").append(l.getCompany()).append('\n');
        if (l.getComment() != null) s.append("Комментарий: ").append(l.getComment()).append('\n');
        s.append('\n');
        if (l.getPage() != null) s.append("Страница: ").append(l.getPage()).append('\n');
        s.append("Время: ").append(TIME.format(l.getCreatedAt())).append(" (МСК)");
        return s.toString();
    }

    static String sotki(int n) {
        int a = n % 10, b = n % 100;
        String word = a == 1 && b != 11 ? "сотка" : a >= 2 && a <= 4 && (b < 12 || b > 14) ? "сотки" : "соток";
        return n + " " + word;
    }
}
