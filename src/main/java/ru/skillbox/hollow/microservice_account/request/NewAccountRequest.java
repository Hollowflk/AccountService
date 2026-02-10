package ru.skillbox.hollow.microservice_account.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class NewAccountRequest {

    private String email;

    private String phone;

    private String country;

    private String city;

    private String firstName;

    private String lastName;

    private LocalDate birthDate;
}
