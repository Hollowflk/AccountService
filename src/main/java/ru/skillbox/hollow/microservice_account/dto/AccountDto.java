package ru.skillbox.hollow.microservice_account.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@ToString
public class AccountDto {

    private UUID id;

    private String email;

    private String phone;

    private String photo;

    private String about;

    private String city;

    private String country;

    private String firstName;

    private String lastName;

    private LocalDateTime regDate;

    private LocalDate birthDate;

    private LocalDateTime lastOnlineTime;

    private boolean isOnline;

    private boolean isBlocked;

    private boolean isDeleted;

    private String photoName;

    private LocalDateTime createdOn;

    private LocalDateTime updatedOne;

    private String emojiStatus;
}
