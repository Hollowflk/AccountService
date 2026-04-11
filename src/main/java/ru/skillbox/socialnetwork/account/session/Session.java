package ru.skillbox.socialnetwork.account.session;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class Session {
    private UUID userId;
    private LocalDateTime lastOnlineTime;
}