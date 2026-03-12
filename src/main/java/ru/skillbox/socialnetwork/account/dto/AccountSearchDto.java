package ru.skillbox.socialnetwork.account.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class AccountSearchDto {

    private List<UUID> ids;
    private String author;
    private String firstName;
    private String lastName;
    private LocalDate birthDateFrom;
    private LocalDate birthDateTo;
    private String city;
    private String country;

    @JsonProperty("isBlocked")
    private boolean isBlocked;

    @JsonProperty("isDeleted")
    private boolean isDeleted;
    private int ageTo;
    private int ageFrom;
}
