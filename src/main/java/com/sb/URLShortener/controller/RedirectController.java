package com.sb.URLShortener.controller;


import com.sb.URLShortener.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Optional;

@RestController
public class RedirectController {
    private final UrlService urlService;

    public RedirectController(UrlService s) {
        this.urlService = s;
    }

    @GetMapping("/{alias}")
    public ResponseEntity<Void> redirect(@PathVariable String alias, HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        String ua = request.getHeader("User-Agent");
        String country = request.getHeader("X-Country"); // optional header from CDN

        Optional<String> opt = urlService.resolve(alias, ip, ua, country);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        String longUrl = opt.get();
        return ResponseEntity.status(302).location(URI.create(longUrl)).build();
    }


}
