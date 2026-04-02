package ru.skillbox.socialnetwork.account.kafka.dto;

import java.util.UUID;

public record BirthDayNotification(
        UUID authorId,
        UUID userId,
        String notificationType,
        String content
) {
}
