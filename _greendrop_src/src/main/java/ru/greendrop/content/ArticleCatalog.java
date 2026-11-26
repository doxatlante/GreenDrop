package ru.greendrop.content;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Статьи блога. Текст лежит в templates/blog/articles/<slug>.html. */
@Component
public class ArticleCatalog {
    private final List<Article> items = List.of(
        new Article("avtopoliv-zimoj", "Как подготовить автополив к зиме",
            "Почему вода в трубах опасна для системы и что нужно сделать перед заморозками."),
        new Article("rulonnyj-ili-posevnoj-gazon", "Рулонный или посевной газон: что выбрать",
            "Сравниваем два способа по срокам, бюджету и особенностям ухода."),
        new Article("nuzhen-li-drenazh", "Как понять, что участку нужен дренаж",
            "Какие признаки указывают на лишнюю воду и чем дренаж отличается от ливнёвки."));

    public List<Article> all() { return items; }

    public Optional<Article> find(String slug) {
        return items.stream().filter(a -> a.slug().equals(slug)).findFirst();
    }
}
