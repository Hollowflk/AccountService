package ru.skillbox.socialnetwork.account.configuration;

import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;
import ru.skillbox.socialnetwork.account.security.JwtService;

import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtHandshakeInterceptor extends HttpSessionHandshakeInterceptor {

    private final JwtService jwtService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        if (request instanceof ServletServerHttpRequest serverHttpRequest) {
            Cookie[] cookies = serverHttpRequest.getServletRequest().getCookies();
            String token = getJwtTokenFromCookie(cookies);

            if (token == null) {
                return false;
            }

            if (!jwtService.validateJwtToken(token)) {
                log.info("Валидация токена не пройдена.");
                return false;
            }
            log.info("Получен jwtToken.");
            UUID userId = jwtService.getUserIdFromToken(token);
            if (userId != null) {
                attributes.put("userId", userId);
            }
        }
        return super.beforeHandshake(request, response, wsHandler, attributes);
    }

    private String getJwtTokenFromCookie(Cookie[] cookies) {
        if (cookies == null || cookies.length == 0) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals("jwt")) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
