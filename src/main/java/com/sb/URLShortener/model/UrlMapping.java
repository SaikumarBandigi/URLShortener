package com.sb.URLShortener.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "url_mapping")
public class UrlMapping {
    @Id
    private String alias; // base62 or custom alias

    @Column(name = "long_url", columnDefinition = "TEXT", nullable = false)
    private String longUrl;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "owner_id")
    private String ownerId;

    @Column(name = "click_count", nullable = false)
    private long clickCount = 0;

    // constructors, getters, setters
    public UrlMapping() {}
    public UrlMapping(String alias, String longUrl, Instant createdAt, Instant expiresAt, String ownerId) {
        this.alias = alias; this.longUrl = longUrl; this.createdAt = createdAt; this.expiresAt = expiresAt; this.ownerId = ownerId;
    }
    // getters and setters ...
    public String getAlias(){return alias;}
    public void setAlias(String a){this.alias=a;}
    public String getLongUrl(){return longUrl;}
    public void setLongUrl(String u){this.longUrl=u;}
    public Instant getCreatedAt(){return createdAt;}
    public void setCreatedAt(Instant i){this.createdAt=i;}
    public Instant getExpiresAt(){return expiresAt;}
    public void setExpiresAt(Instant e){this.expiresAt=e;}
    public String getOwnerId(){return ownerId;}
    public void setOwnerId(String o){this.ownerId=o;}
    public long getClickCount() { return clickCount; }
    public void setClickCount(long clickCount) { this.clickCount = clickCount; }
    public void incrementClickCount() { this.clickCount++; }
}
