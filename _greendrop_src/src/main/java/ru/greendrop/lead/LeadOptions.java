package ru.greendrop.lead;

import java.util.List;

/** Варианты, которые посетитель может выбрать в форме. */
public final class LeadOptions {
    public static final List<String> SERVICES = List.of(
            "Автополив", "Газон", "Благоустройство", "Ландшафтный дизайн", "Освещение",
            "Озеленение и уход", "Комплекс работ", "Пока не знаю");
    public static final List<String> CONTACT_METHODS = List.of(
            "Позвонить", "Написать в Telegram", "Написать в MAX");

    private LeadOptions() { }
}
