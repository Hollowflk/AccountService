package ru.skillbox.socialnetwork.account.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @InjectMocks
    private JwtService jwtService;

    @Mock
    private RestTemplate restTemplate;

    @Test
    @DisplayName("Достать userId из токена.")
    void getUserIdFromToken() {
        UUID expectedId = UUID.fromString("834ebe3d-1824-464a-8346-dc73f8c62e07");
        String jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiI4MzRlYmUzZC0xODI0LTQ2NGEtODM0Ni1kYzczZjhjNjJlMDcifQ.aXx6ULzlPZZaA07A7vBqseMR1ayRBax9rmox_5SEVRM";

        UUID userId = jwtService.getUserIdFromToken(jwtToken);

        assertThat(expectedId).isEqualTo(userId);
    }

    @Test
    @DisplayName("Приходит невалидный UUID.")
    void noValidUUID() {
        String jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiJkenhjcXdlIn0.HMJZ0EAzDDh-RXzAh0MacEZ71iGPyKxKph0_inDkaa8";
        assertThrows(IllegalArgumentException.class, () -> jwtService.getUserIdFromToken(jwtToken));
    }

    @Test
    @DisplayName("Нет userId")
    void noUserId() {
        String jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJzZHNkcyJ9.n2I5Vnk--dJfqGF31J-1k5FXrwqMCXRmcu3pDiYkiCQ";
        assertThrows(NullPointerException.class, () -> jwtService.getUserIdFromToken(jwtToken));
    }

    @Test
    @DisplayName("Проверка токена. True.")
    void validateJwtTokenIfReturnTrue() {
        String jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiI4MzRlYmUzZC0xODI0LTQ2NGEtODM0Ni1kYzczZjhjNjJlMDcifQ.aXx6ULzlPZZaA07A7vBqseMR1ayRBax9rmox_5SEVRM";
        String tokenValidUrl = "http://localhost:8080/api/v1/auth/validate";
        ReflectionTestUtils.setField(jwtService, "tokenValidUrl",tokenValidUrl);
        String url = tokenValidUrl + "?token=" + jwtToken;
        ResponseEntity<Boolean> response = ResponseEntity.ok(Boolean.TRUE);
        when(restTemplate.getForEntity(url, Boolean.class)).thenReturn(response);

        assertTrue(jwtService.validateJwtToken(jwtToken));
        verify(restTemplate).getForEntity(url, Boolean.class);
    }

    @Test
    @DisplayName("Проверка токена. False.")
    void validateJwtTokenIfReturnFalse() {
        String jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiI4MzRlYmUzZC0xODI0LTQ2NGEtODM0Ni1kYzczZjhjNjJlMDcifQ.aXx6ULzlPZZaA07A7vBqseMR1ayRBax9rmox_5SEVRM";
        String tokenValidUrl = "http://localhost:8080/api/v1/auth/validate";
        ReflectionTestUtils.setField(jwtService, "tokenValidUrl",tokenValidUrl);
        String url = tokenValidUrl + "?token=" + jwtToken;
        ResponseEntity<Boolean> response = ResponseEntity.ok(Boolean.FALSE);
        when(restTemplate.getForEntity(url, Boolean.class)).thenReturn(response);

        assertFalse(jwtService.validateJwtToken(jwtToken));
        verify(restTemplate).getForEntity(url, Boolean.class);
    }

    @Test
    @DisplayName("Проверка токена. Если вернулся null")
    void validJwtTokenIfReturnNull() {
        String jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiI4MzRlYmUzZC0xODI0LTQ2NGEtODM0Ni1kYzczZjhjNjJlMDcifQ.aXx6ULzlPZZaA07A7vBqseMR1ayRBax9rmox_5SEVRM";
        String tokenValidUrl = "http://localhost:8080/api/v1/auth/validate";
        ReflectionTestUtils.setField(jwtService, "tokenValidUrl",tokenValidUrl);
        String url = tokenValidUrl + "?token=" + jwtToken;
        ResponseEntity<Boolean> response = ResponseEntity.ok(null);
        when(restTemplate.getForEntity(url, Boolean.class)).thenReturn(response);

        assertFalse(jwtService.validateJwtToken(jwtToken));
        verify(restTemplate).getForEntity(url, Boolean.class);
    }
}