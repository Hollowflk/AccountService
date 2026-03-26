package ru.skillbox.socialnetwork.account.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserRegisteredEvent(
        UUID userID,
        String email,
        String firstName,
        String lastName,
        LocalDateTime timeCreated
) {
}
