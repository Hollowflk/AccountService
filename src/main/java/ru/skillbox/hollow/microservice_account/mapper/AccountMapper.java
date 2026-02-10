package ru.skillbox.hollow.microservice_account.mapper;

import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;
import ru.skillbox.hollow.microservice_account.dto.AccountDto;
import ru.skillbox.hollow.microservice_account.model.Account;
import ru.skillbox.hollow.microservice_account.request.NewAccountRequest;

@Component
@Mapper(componentModel = "spring")
public interface AccountMapper {

    Account toEntity(AccountDto dto);
    Account toEntity(NewAccountRequest newAccountRequest);
    AccountDto toDto(Account entity);
}
