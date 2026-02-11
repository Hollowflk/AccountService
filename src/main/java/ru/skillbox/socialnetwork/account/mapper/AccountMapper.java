package ru.skillbox.socialnetwork.account.mapper;

import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.request.NewAccountRequest;

@Component
@Mapper(componentModel = "spring")
public interface AccountMapper {

    Account toEntity(AccountDto dto);
    Account toEntity(NewAccountRequest newAccountRequest);
    AccountDto toDto(Account entity);
}
