package com.example.URL.Shortener.Repository;

import com.example.URL.Shortener.Model.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UrlRepository extends JpaRepository<Url,Long> {

    public Url findByShortLink(String shortLink);
    List<Url> findByExpirationDateBefore(LocalDateTime time);
}
