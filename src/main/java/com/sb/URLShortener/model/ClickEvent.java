package com.sb.URLShortener.model;



import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "click_event")
public class ClickEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String alias;

    @Column(length = 45) // IPv6 max length
    private String ip;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    @Column(length = 100)
    private String country;

    @Column(nullable = false)
    private Instant timestamp;

    public ClickEvent() {}

    public ClickEvent(String alias, String ip, String userAgent, String country, Instant timestamp) {
        this.alias = alias;
        this.ip = ip;
        this.userAgent = userAgent;
        this.country = country;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }

    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
