package com.example.URL.Shortener.Service;

import com.example.URL.Shortener.Model.Url;
import com.example.URL.Shortener.Model.UrlDto;
import com.example.URL.Shortener.Repository.UrlRepository;
import com.google.common.hash.Hashing;
import io.micrometer.common.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Component
public class UrlServiceImpl implements URLService{

    @Autowired
    private UrlRepository repo;
    @Override
    public Url generateShortLink(UrlDto urlDTO) {
        if(StringUtils.isNotEmpty(urlDTO.getUrl()))
        {
            String encodedUrl=encodedUrl(urlDTO.getUrl());
            Url urlToPersist=new Url();
            urlToPersist.setCreationDate(LocalDateTime.now());
            urlToPersist.setOriginalURL(urlDTO.getUrl());
            urlToPersist.setShortLink(encodedUrl);
            urlToPersist.setExpirationDate(getExpirationDate(urlDTO.getExpirationDate(),urlToPersist.getCreationDate()));

            return persistShortLink(urlToPersist);
        }
        return null;
    }

    private LocalDateTime getExpirationDate(String expirationDate, LocalDateTime creationDate) {
        if(StringUtils.isBlank(expirationDate)){
            return creationDate.plusSeconds(120);
        }
        return LocalDateTime.parse(expirationDate);
    }

    private String encodedUrl(String url) {
        String encodedUrl="";
        LocalDateTime time=LocalDateTime.now();
        encodedUrl= Hashing.adler32()
                .hashString(url.concat(time.toString()), StandardCharsets.UTF_8)
                .toString();

        return encodedUrl;
    }

    @Override
    public Url persistShortLink(Url url) {
        return repo.save(url);
    }

    @Override
    public Url getEncodedURL(String url) {
        return repo.findByShortLink(url);
    }

    @Override
    public void deleteShortLink(Url url) {
        repo.delete(url);
    }
}
