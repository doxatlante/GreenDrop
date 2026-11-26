package ru.greendrop.content;

import java.util.List;

public record ServiceItem(String slug, String name, String leadOption, String icon, String summary,
                          String heroTitle, String heroText, List<Point> includes, List<String> suits, List<Faq> faq) {
    public record Point(String title, String text) { }
    public record Faq(String question, String answer) { }
}
