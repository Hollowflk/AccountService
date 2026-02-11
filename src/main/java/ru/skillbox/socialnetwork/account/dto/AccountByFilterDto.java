package ru.skillbox.socialnetwork.account.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountByFilterDto {

    private AccountSearchDto accountSearchDto;
    private int pageSize;
    private int pageNumber;
}
