package com.example.URL.Shortener.Service;

import com.example.URL.Shortener.Model.UrlDto;
import com.example.URL.Shortener.Model.Url;
import org.springframework.stereotype.Service;

import java.net.URL;

@Service
public interface URLService {
    public Url generateShortLink(UrlDto urlDTO);
    public Url persistShortLink(Url url);
    public Url getEncodedURL(String url);
    public void deleteShortLink(Url url);

}
