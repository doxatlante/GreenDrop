package ru.greendrop.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Контакты и контент сайта из application.yml. */
@ConfigurationProperties("site")
public record SiteProperties(
        String name, String baseUrl, String region, String warranty, String phone, String telegram,
        String email, String legalName, String inn,
        List<Project> projects, List<Review> reviews, List<Member> team) {

    public SiteProperties {
        projects = projects == null ? List.of() : projects;
        reviews = reviews == null ? List.of() : reviews;
        team = team == null ? List.of() : team;
        baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public String phoneHref() { return "tel:+" + phone.replaceAll("\\D", ""); }
    public String telegramUrl() { return "https://t.me/" + telegram; }
    public boolean hasEmail() { return email != null && !email.isBlank(); }
    public boolean hasLegal() { return legalName != null && !legalName.isBlank(); }

    public record Project(String title, String location, String area, String work,
                          String image, String beforeImage, String afterImage) {
        public boolean hasComparison() {
            return beforeImage != null && !beforeImage.isBlank() && afterImage != null && !afterImage.isBlank();
        }
    }
    public record Review(String author, String location, String text) { }
    public record Member(String name, String role, String photo) { }
}
