package com.sb.URLShortener.controller;


import com.sb.URLShortener.model.UrlMapping;
import com.sb.URLShortener.service.UrlService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class InfoController {
    private final UrlService urlService;

    public InfoController(UrlService s) {
        this.urlService = s;
    }

    @GetMapping("/info/{alias}")
    public ResponseEntity<?> info(@PathVariable String alias) {
        Optional<UrlMapping> m = urlService.getInfo(alias);
        return m.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

}
