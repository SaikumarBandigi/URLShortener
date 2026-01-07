package com.sb.URLShortener.service;


import com.sb.URLShortener.model.ClickEvent;
import com.sb.URLShortener.repository.ClickEventRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AnalyticsService {
    private final KafkaTemplate<String, String> kafkaTemplate; // may be null if not configured
    private final ClickEventRepository clickEventRepository;

    public AnalyticsService(KafkaTemplate<String, String> kafkaTemplate, ClickEventRepository clickEventRepository) {
        this.kafkaTemplate = kafkaTemplate;
        this.clickEventRepository = clickEventRepository;
    }

    @Async
    public void recordClick(String alias, String ip, String ua, String country) {
        try {
            if (kafkaTemplate != null) {
                // simple JSON payload
                String payload = String.format("{\"alias\":\"%s\",\"ip\":\"%s\",\"ua\":\"%s\",\"country\":\"%s\",\"ts\":\"%s\"}",
                        alias, ip, ua, country, Instant.now().toString());
                kafkaTemplate.send("clicks", alias, payload);
                return;
            }
        } catch (Exception ignored) {
        }

        // fallback: persist to DB
        ClickEvent e = new ClickEvent();
        e.setAlias(alias);
        e.setIp(ip);
        e.setUserAgent(ua);
        e.setCountry(country);
        e.setTimestamp(Instant.now());
        clickEventRepository.save(e);
    }

}
