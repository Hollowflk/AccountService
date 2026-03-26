package ru.skillbox.socialnetwork.account.security;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class JwtService {

    @Value("${token.valid-url}")
    private String tokenValidUrl;

    private final RestTemplate restTemplate;

    public UUID getUserIdFromToken(String token) {
        String[] parts = token.split("\\.");
        Base64.Decoder decoder = Base64.getUrlDecoder();
        String payload = new String(decoder.decode(parts[1]));
        JsonObject json = JsonParser.parseString(payload).getAsJsonObject();
        String id = json.get("userId").getAsString();
        id = id.replace("\"", "");
        return UUID.fromString(id);
    }

    public boolean validateJwtToken(String token) {
        String url = tokenValidUrl + "?token=" + token;
        ResponseEntity<Boolean> isValid = restTemplate.getForEntity(url, Boolean.class);
        return Boolean.TRUE.equals(isValid.getBody());
    }
}
