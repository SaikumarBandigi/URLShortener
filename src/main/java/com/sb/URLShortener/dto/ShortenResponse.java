package com.sb.URLShortener.dto;

public class ShortenResponse {
    private String shortUrl;
    private String alias;
    // constructor/getters setters

    public String getShortUrl() {
        return shortUrl;
    }

    public void setShortUrl(String shortUrl) {
        this.shortUrl = shortUrl;
    }

    public String getAlias() {
        return alias;
    }

    public ShortenResponse( ) {
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public ShortenResponse(String shortUrl, String alias) {
        this.shortUrl = shortUrl;
        this.alias = alias;
    }


}