package ru.skillbox.hollow.microservice_account.service.impl;

import ru.skillbox.hollow.microservice_account.model.Account;
import ru.skillbox.hollow.microservice_account.request.NewAccountRequest;

import java.util.UUID;

public interface AccountService {

    Account getAccount(UUID id);
    Account createAccount(NewAccountRequest request);
    void block(UUID accountId);
    void delete(UUID accountId);
}
