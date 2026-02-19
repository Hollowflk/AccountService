package ru.skillbox.socialnetwork.account.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.skillbox.socialnetwork.account.dto.AccountByFilterDto;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.dto.AccountSearchDto;
import ru.skillbox.socialnetwork.account.event.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.model.Account;

import java.util.List;
import java.util.UUID;

public interface AccountService {

    Page<AccountDto> findAll(Pageable pageable);

    Page<AccountDto> findByFilter(AccountByFilterDto filterDto);

    Account getAccount(UUID id);

    Page<AccountDto> search(AccountSearchDto searchDto, Pageable pageable);

    List<AccountDto> find(List<String> accountsIds);

    Page<Account> findAccountsByIds(List<String> ids, Pageable pageable);

    Account createAccount(UserRegisteredEvent registeredEvent);

    Account update(UUID userId, AccountDto dto);

    void block(UUID accountId);

    void delete(UUID accountId);
}