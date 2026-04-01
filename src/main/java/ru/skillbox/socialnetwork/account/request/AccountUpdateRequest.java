package ru.skillbox.socialnetwork.account.request;

import java.time.LocalDate;

public record AccountUpdateRequest(
        String about,
        LocalDate birthDate,
        String city,
        String country,
        String emojiStatus,
        String firstName,
        String lastName,
        String phone,
        String photo,
        String profileCover
) {
}