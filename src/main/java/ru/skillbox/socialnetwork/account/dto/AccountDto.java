package ru.skillbox.socialnetwork.account.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@ToString
public class AccountDto {

    private UUID id;

    private String email;

    private String phone;

    private String photo;

    private String profileCover;

    private String about;

    private String city;

    private String country;

    private String firstName;

    private String lastName;

    private LocalDateTime regDate;

    private LocalDate birthDate;

    private LocalDateTime lastOnlineTime;

    @JsonProperty("isOnline")
    private boolean online;

    @JsonProperty("isBlocked")
    private boolean blocked;

    @JsonProperty("isDeleted")
    private boolean deleted;

    private String photoName;

    private LocalDateTime createdOn;

    private LocalDateTime updatedOn;

    private String emojiStatus;
}
