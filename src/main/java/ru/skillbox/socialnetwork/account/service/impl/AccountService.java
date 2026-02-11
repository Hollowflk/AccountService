package ru.skillbox.socialnetwork.account.service.impl;

import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.request.NewAccountRequest;

import java.util.UUID;

public interface AccountService {

    Account getAccount(UUID id);
    Account createAccount(NewAccountRequest request);
    void block(UUID accountId);
    void delete(UUID accountId);
}
