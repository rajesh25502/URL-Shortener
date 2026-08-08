package com.example.URL.Shortener.Controller;

import com.example.URL.Shortener.Model.Url;
import com.example.URL.Shortener.Model.UrlDto;
import com.example.URL.Shortener.Model.UrlErrorResponseDto;
import com.example.URL.Shortener.Model.UrlResponseDto;
import com.example.URL.Shortener.Service.URLService;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/urlShortening")
public class UrlShorteningController {
    @Autowired
    private URLService urlService;

    @PostMapping("/generate")
    public ResponseEntity<?> generateShortLink(@RequestBody UrlDto urlDto)
    {
        Url urlToRet=urlService.generateShortLink(urlDto);
        if(urlToRet!=null)
        {
            UrlResponseDto response=new UrlResponseDto();
            response.setOriginalUrl(urlToRet.getOriginalURL());
            response.setExpirationDate(urlToRet.getExpirationDate());
            response.setShortLink(urlToRet.getShortLink());
            return new ResponseEntity<UrlResponseDto>(response, HttpStatus.OK);
        }
        UrlErrorResponseDto errorResponse=new UrlErrorResponseDto();
        errorResponse.setError("There was an error processing your request : please try again");
        errorResponse.setStatus("404");
        return new ResponseEntity<UrlErrorResponseDto>(errorResponse,HttpStatus.BAD_REQUEST);
    }
    @GetMapping("/{shortlink}")
    public ResponseEntity<?> redirectToOriginalUrl(@PathVariable String shortlink)
    {
        if(StringUtils.isEmpty(shortlink))
        {
            UrlErrorResponseDto errorResponse=new UrlErrorResponseDto();
            errorResponse.setError("Invalid url");
            errorResponse.setStatus("404");
            return new ResponseEntity<UrlErrorResponseDto>(errorResponse,HttpStatus.BAD_REQUEST);
        }
        Url urlToRet=urlService.getEncodedURL(shortlink);
        if(urlToRet==null)
        {
            UrlErrorResponseDto errorResponse=new UrlErrorResponseDto();
            errorResponse.setError("This url does not exist");
            errorResponse.setStatus("404");
            return new ResponseEntity<UrlErrorResponseDto>(errorResponse,HttpStatus.BAD_REQUEST);
        }

        if(urlToRet.getExpirationDate().isBefore(LocalDateTime.now()))
        {
            urlService.deleteShortLink(urlToRet);
            UrlErrorResponseDto errorResponse=new UrlErrorResponseDto();
            errorResponse.setError("Url is expired");
            errorResponse.setStatus("404");
            return new ResponseEntity<UrlErrorResponseDto>(errorResponse,HttpStatus.BAD_REQUEST);
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .header("Location", urlToRet.getOriginalURL())
                .build();
    }
}
