package ru.skillbox.socialnetwork.account.session;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class SessionManager {

    private static final Map<UUID, Session> sessions = new ConcurrentHashMap<>();
    private final AccountRepository accountRepository;


    @Transactional
    public void addSession(UUID userId) {
        LocalDateTime now = LocalDateTime.now();
        sessions.compute(userId, ((id, session) -> {
            if (session == null) {
                accountRepository.updateOnlineStatus(List.of(userId), true, now);
                log.info("Добавлена сессия.");
                return new Session(userId, now);
            } else {
                session.setLastOnlineTime(now);
                log.info("Сессия уже существует.");
                return session;
            }
        }));
    }

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.MINUTES)
    public void removeSession() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(5);
        List<UUID> userOffline = new ArrayList<>();

        sessions.forEach(((uuid, session) -> {
            if (session.getLastOnlineTime().isBefore(threshold)) {
                userOffline.add(session.getUserId());
                sessions.remove(session.getUserId());
            }
        }));

        if (!userOffline.isEmpty()) {
            accountRepository.updateOnlineStatus(userOffline, false, LocalDateTime.now());
        }
        log.info("Sessions: {}", sessions.size());
    }
}
