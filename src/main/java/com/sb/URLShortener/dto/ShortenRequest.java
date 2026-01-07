package com.sb.URLShortener.dto;

import jakarta.validation.constraints.NotBlank;

public class ShortenRequest {
    @NotBlank
    private String url;
    private String customAlias;
    private String expiry; // ISO-8601 string optional
    private String ownerId;

    // getters and setters


    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getCustomAlias() {
        return customAlias;
    }

    public void setCustomAlias(String customAlias) {
        this.customAlias = customAlias;
    }

    public String getExpiry() {
        return expiry;
    }

    public void setExpiry(String expiry) {
        this.expiry = expiry;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }
}