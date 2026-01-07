package com.sb.URLShortener.controller;


import com.sb.URLShortener.dto.ShortenRequest;
import com.sb.URLShortener.dto.ShortenResponse;
import com.sb.URLShortener.service.UrlService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/api")
public class ShortenController {
        private final UrlService urlService;
    private final String baseUrl = "http://localhost:8080/"; // change to t.ly domain in prod

    public ShortenController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping("/shorten")
    public ResponseEntity<ShortenResponse> shorten(@Valid @RequestBody ShortenRequest req) {
        Instant expiry = null;
        if (req.getExpiry() != null && !req.getExpiry().isBlank()) {
            try {
                expiry = Instant.parse(req.getExpiry());
            } catch (DateTimeParseException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        try {
            String alias = urlService.createShortUrl(req.getUrl(), req.getCustomAlias(), expiry, req.getOwnerId());
            ShortenResponse res = new ShortenResponse();
            res.setAlias(alias);
            res.setShortUrl(baseUrl + alias);
            return ResponseEntity.ok(res);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ShortenResponse(null, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ShortenResponse(null, "internal"));
        }
    }


}
