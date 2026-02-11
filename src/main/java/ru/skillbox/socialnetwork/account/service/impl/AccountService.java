package ru.skillbox.socialnetwork.account.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.skillbox.socialnetwork.account.dto.AccountByFilterDto;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.request.NewAccountRequest;

import java.util.UUID;

public interface AccountService {

    Page<AccountDto> findAll(Pageable pageable);
    Page<AccountDto> findByFilter(AccountByFilterDto filterDto);
    Account getAccount(UUID id);
    Account createAccount(NewAccountRequest request);
    void block(UUID accountId);
    void delete(UUID accountId);
}
