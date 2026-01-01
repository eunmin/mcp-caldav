package com.mcp_caldav.caldav;

import com.mcp_caldav.config.CalDavProperties;
import com.mcp_caldav.config.JwtContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CalDavClient {

    private static final Logger log = LoggerFactory.getLogger(CalDavClient.class);

    private final RestClient restClient;

    public CalDavClient(CalDavProperties properties) {
        this.restClient = RestClient.builder()
            .baseUrl(properties.url())
            .build();
    }

    private String getAuthHeader() {
        String token = JwtContextHolder.getToken();
        return "Bearer " + token;
    }

    public String getUserId() {
        String userId = JwtContextHolder.getUserId();
        log.info("getUserId - from ThreadLocal: '{}'", userId);
        return userId != null ? userId : "";
    }

    public String options(String path) {
        return restClient.options()
            .uri(path)
            .header(HttpHeaders.AUTHORIZATION, getAuthHeader())
            .retrieve()
            .body(String.class);
    }

    public String propfind(String path, String body, int depth) {
        return restClient.method(org.springframework.http.HttpMethod.valueOf("PROPFIND"))
            .uri(path)
            .header(HttpHeaders.AUTHORIZATION, getAuthHeader())
            .header("Depth", String.valueOf(depth))
            .contentType(MediaType.APPLICATION_XML)
            .body(body)
            .retrieve()
            .body(String.class);
    }

    public String proppatch(String path, String body) {
        return restClient.method(org.springframework.http.HttpMethod.valueOf("PROPPATCH"))
            .uri(path)
            .header(HttpHeaders.AUTHORIZATION, getAuthHeader())
            .contentType(MediaType.APPLICATION_XML)
            .body(body)
            .retrieve()
            .body(String.class);
    }

    public String mkcalendar(String path, String body) {
        return restClient.method(org.springframework.http.HttpMethod.valueOf("MKCALENDAR"))
            .uri(path)
            .header(HttpHeaders.AUTHORIZATION, getAuthHeader())
            .contentType(MediaType.APPLICATION_XML)
            .body(body)
            .retrieve()
            .body(String.class);
    }

    public String report(String path, String body, int depth) {
        return restClient.method(org.springframework.http.HttpMethod.valueOf("REPORT"))
            .uri(path)
            .header(HttpHeaders.AUTHORIZATION, getAuthHeader())
            .header("Depth", String.valueOf(depth))
            .contentType(MediaType.APPLICATION_XML)
            .body(body)
            .retrieve()
            .body(String.class);
    }

    public String get(String path) {
        return restClient.get()
            .uri(path)
            .header(HttpHeaders.AUTHORIZATION, getAuthHeader())
            .retrieve()
            .body(String.class);
    }

    public String put(String path, String icalData, String etag) {
        RestClient.RequestBodySpec request = restClient.put()
            .uri(path)
            .header(HttpHeaders.AUTHORIZATION, getAuthHeader())
            .contentType(MediaType.parseMediaType("text/calendar; charset=utf-8"));

        if (etag != null && !etag.isEmpty()) {
            request = request.header("If-Match", etag);
        }

        return request
            .body(icalData)
            .retrieve()
            .body(String.class);
    }

    public void delete(String path) {
        restClient.delete()
            .uri(path)
            .header(HttpHeaders.AUTHORIZATION, getAuthHeader())
            .retrieve()
            .toBodilessEntity();
    }
}
