package ru.skillbox.socialnetwork.account.webSocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import ru.skillbox.socialnetwork.account.mapper.AccountMapper;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.service.impl.AccountService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

//@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocket extends TextWebSocketHandler {

    private static final Map<UUID, Set<String>> sessions = new ConcurrentHashMap<>();
    private final AccountService accountService;
    private final AccountMapper mapper;


    @Override
    public void afterConnectionEstablished(WebSocketSession session){
        UUID userId = UUID.fromString(session.getAttributes().get("userId").toString());
        Account account = mapper.toEntity(accountService.getAccount(userId));
        if (!account.isOnline()) {
            account.setOnline(true);
            accountService.save(account);
            log.info("У пользователя с id {} изменен статус онлайн: {}", account.getId(), account.isOnline());
        }
        addSession(account.getId(), session.getId());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status){
        Optional<UUID> userId = sessions.entrySet().stream()
                .filter(entry -> entry.getValue().contains(session.getId()))
                .map(Map.Entry::getKey)
                .findFirst();

        if (userId.isEmpty()) {
            return;
        }

        Account account = mapper.toEntity(accountService.getAccount(userId.get()));
        account.setOnline(false);
        accountService.save(account);
        log.info("У пользователя с id {} изменен статус онлайн: {}", account.getId(), account.isOnline());
        sessions.remove(account.getId());
    }

    private void addSession(UUID userId, String sessionId) {
        sessions.computeIfAbsent(userId, key -> ConcurrentHashMap.newKeySet())
                .add(sessionId);
    }
}
