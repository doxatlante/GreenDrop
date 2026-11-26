package ru.greendrop.lead;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.Instant;

@Entity
@Table(name = "leads")
public class Lead {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private Instant createdAt;
    @Column(nullable = false, length = 40) private String service;
    private Integer area;
    @Column(nullable = false, length = 80) private String name;
    @Column(nullable = false, length = 20) private String phone;
    @Column(nullable = false, length = 40) private String contactMethod;
    @Column(length = 120) private String company;
    @Column(length = 1000) private String comment;
    @Column(length = 200) private String page;
    private Instant deliveredAt;
    @Column(nullable = false) private int attempts;
    @Column(nullable = false) private Instant nextAttemptAt;

    protected Lead() { }

    public Lead(LeadRequest r, Instant now) {
        createdAt = now;
        nextAttemptAt = now;
        service = r.service();
        area = r.area();
        name = r.name().trim();
        phone = PhoneFormat.normalize(r.phone());
        contactMethod = r.contactMethod();
        company = blankToNull(r.company());
        comment = blankToNull(r.comment());
        page = blankToNull(r.page());
    }

    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }

    public void markDelivered(Instant now) { deliveredAt = now; }

    /** Каждая следующая попытка позже предыдущей, но не реже чем раз в 30 минут. */
    public void markFailed(Instant now) {
        attempts++;
        nextAttemptAt = now.plus(Duration.ofMinutes(Math.min(attempts, 30)));
    }

    public Long getId() { return id; }
    public Instant getCreatedAt() { return createdAt; }
    public String getService() { return service; }
    public Integer getArea() { return area; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getContactMethod() { return contactMethod; }
    public String getCompany() { return company; }
    public String getComment() { return comment; }
    public String getPage() { return page; }
    public Instant getDeliveredAt() { return deliveredAt; }
    public int getAttempts() { return attempts; }
}
