package ru.skillbox.socialnetwork.account.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.springframework.stereotype.Component;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.event.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.model.Account;

@Component
@Mapper(componentModel = "spring")
public interface AccountMapper {

    Account toEntity(AccountDto dto);

    @Mappings({
            @Mapping(source = "userID", target = "id"),
            @Mapping(source = "timeCreated", target = "createdOn")
    })
    Account toEntity(UserRegisteredEvent registeredEvent);
    AccountDto toDto(Account entity);
}
