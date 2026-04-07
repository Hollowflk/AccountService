package ru.skillbox.socialnetwork.account.security;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenFilterTest {

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private TokenFilter tokenFilter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private MockFilterChain filterChain ;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();
    }

    @Test
    @DisplayName("Нет Authorization.")
    void noAuthorization() throws ServletException, IOException {
        tokenFilter.doFilterInternal(request, response, filterChain);
        verify(jwtService, never()).validateJwtToken(any(String.class));
        verify(jwtService, never()).getUserIdFromToken(any(String.class));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    @DisplayName("Authorization есть, но нет Bearer.")
    void noBearer() throws ServletException, IOException {
        request.addHeader("Authorization", "blabla");
        tokenFilter.doFilterInternal(request, response, filterChain);
        verify(jwtService, never()).validateJwtToken(any(String.class));
        verify(jwtService, never()).getUserIdFromToken(any(String.class));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    @DisplayName("Валидный Authorization.")
    void validAuthorization() throws ServletException, IOException {
        UUID userId = UUID.fromString("834ebe3d-1824-464a-8346-dc73f8c62e07");
        String jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiI4MzRlYmUzZC0xODI0LTQ2NGEtODM0Ni1kYzczZjhjNjJlMDcifQ.aXx6ULzlPZZaA07A7vBqseMR1ayRBax9rmox_5SEVRM";
        request.addHeader("Authorization", "Bearer " + jwtToken);

        when(jwtService.validateJwtToken(any(String.class))).thenReturn(true);
        when(jwtService.getUserIdFromToken(any(String.class))).thenReturn(userId);

        tokenFilter.doFilterInternal(request, response, filterChain);

        verify(jwtService, times(1)).validateJwtToken(any(String.class));
        verify(jwtService, times(1)).getUserIdFromToken(any(String.class));
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        Authentication authorization = SecurityContextHolder.getContext().getAuthentication();
        assertThat(userId).isEqualTo(authorization.getPrincipal());
    }

    @Test
    @DisplayName("Не валидный token.")
    void noValidToken() throws ServletException, IOException {
        String jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiJkc2RzZmR6eGMifQ.g-imCow36b10MLwTbBTZQJTfM5HIDbH_qLrKbHBNNj8";
        request.addHeader("Authorization", "Bearer " + jwtToken);

        when(jwtService.validateJwtToken(any(String.class))).thenReturn(false);

        tokenFilter.doFilterInternal(request, response, filterChain);

        verify(jwtService, times(1)).validateJwtToken(any(String.class));
        verify(jwtService, never()).getUserIdFromToken(any(String.class));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    @DisplayName("Работа фильтра продолжиться, даже если было исключение.")
    void throwsException() throws ServletException, IOException {
        String jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiJkc2RzZmR6eGMifQ.g-imCow36b10MLwTbBTZQJTfM5HIDbH_qLrKbHBNNj8";
        request.addHeader("Authorization", "Bearer " + jwtToken);

        when(jwtService.validateJwtToken(jwtToken)).thenThrow(new RuntimeException("Не удалось выполнить аутентификацию."));

        tokenFilter.doFilterInternal(request, response, filterChain);

        verify(jwtService).validateJwtToken(any(String.class));
        verify(jwtService, never()).getUserIdFromToken(any(String.class));

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}