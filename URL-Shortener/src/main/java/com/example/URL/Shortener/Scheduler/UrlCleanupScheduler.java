package com.example.URL.Shortener.Scheduler;

import com.example.URL.Shortener.Model.Url;
import com.example.URL.Shortener.Repository.UrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class UrlCleanupScheduler {

    @Autowired
    private UrlRepository repo;

    @Scheduled(fixedRate = 60000) // runs every 60 seconds
    public void deleteExpiredUrls() {
        List<Url> expiredUrls = repo.findByExpirationDateBefore(LocalDateTime.now());

        if (!expiredUrls.isEmpty()) {
            repo.deleteAll(expiredUrls);
            System.out.println("Deleted expired URLs: " + expiredUrls.size());
        }
    }
}
