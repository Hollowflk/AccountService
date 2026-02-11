package ru.skillbox.socialnetwork.account.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.exception.AccountNotFoundException;
import ru.skillbox.socialnetwork.account.mapper.AccountMapper;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;
import ru.skillbox.socialnetwork.account.request.NewAccountRequest;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository repository;
    private final AccountMapper mapper;

    @Override
    public Page<AccountDto> findAll(Pageable pageable) {
        log.info("Поиск всех аккаунтов.");
        Page<Account> accounts = repository.findAll(pageable);
        return accounts.map(mapper::toDto);
    }

    @Override
    public Account getAccount(UUID id) {
        log.info("Поиск пользователя с id {}", id);
        return repository.findById(id).orElseThrow(
                () -> new AccountNotFoundException(MessageFormat.format("Аккаунт с таким id {0} не найден.", id))
        );
    }

    @Override
    @Transactional
    public Account createAccount(NewAccountRequest request) {
        Account newAccount = mapper.toEntity(request);
        newAccount.setId(UUID.randomUUID());
        newAccount.setRegDate(LocalDateTime.now());
        newAccount.setLastOnlineTime(LocalDateTime.now());
        newAccount.setOnline(false);
        newAccount.setBlocked(false);
        newAccount.setDeleted(false);
        newAccount.setCreatedOn(LocalDateTime.now());
        newAccount.setUpdatedOn(LocalDateTime.now());
        repository.save(newAccount);
        log.info("Новый аккаунт с id {} создан.", newAccount.getId());
        return newAccount;
    }

    @Override
    @Transactional
    public void block(UUID accountId) {
        Account account = repository.findById(accountId).orElseThrow(
                () -> new AccountNotFoundException(MessageFormat.format("Аккаунт с таким id {0} не найден.", accountId))
        );
        account.setBlocked(true);
        repository.save(account);
        log.info("Аккаунт с id {} заблокирован.", accountId);
    }

    @Override
    @Transactional
    public void delete(UUID accountId) {
        Account account = repository.findById(accountId).orElseThrow(
                () -> new AccountNotFoundException(MessageFormat.format("Аккаунт с таким id {0} не найден.", accountId))
        );
        repository.delete(account);
        log.info("Аккаунт с id: {} удалён.", accountId);
    }
}
