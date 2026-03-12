package ru.skillbox.socialnetwork.account.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class AccountByFilterDto {

    private AccountSearchDto accountSearchDto;
    private int pageSize;
    private int pageNumber;
}
