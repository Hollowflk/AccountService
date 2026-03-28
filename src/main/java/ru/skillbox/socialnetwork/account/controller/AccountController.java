package ru.skillbox.socialnetwork.account.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.skillbox.socialnetwork.account.dto.AccountByFilterDto;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.dto.AccountSearchDto;
import ru.skillbox.socialnetwork.account.event.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.mapper.AccountMapper;
import ru.skillbox.socialnetwork.account.request.AccountUpdateRequest;
import ru.skillbox.socialnetwork.account.service.impl.AccountService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final AccountMapper mapper;

    @GetMapping("/me")
    public AccountDto getMe(@AuthenticationPrincipal UUID userId) {
        return accountService.getAccount(userId);
    }

    @PutMapping("/me")
    public AccountDto updateMe(@AuthenticationPrincipal UUID userId, @RequestBody AccountUpdateRequest updateRequest) {
        return accountService.update(userId, updateRequest);
    }

    @DeleteMapping("/me")
    public void deleteMe(@AuthenticationPrincipal UUID userId) {
        accountService.delete(userId);
    }

    @PostMapping
    public AccountDto createAccount(@RequestBody UserRegisteredEvent registeredEvent) {
        return accountService.createAccount(registeredEvent);
    }

    @GetMapping
    public Page<AccountDto> getAccount(Pageable pageable) {
        return accountService.findAll(pageable);
    }

    @PostMapping("/searchByFilter")
    public Page<AccountDto> searchByFilter(@RequestBody AccountByFilterDto accountByFilterDto) {
        return accountService.findByFilter(accountByFilterDto);
    }

    @GetMapping("/{id}")
    public AccountDto getAccountById(@PathVariable("id") UUID accountId) {
        return accountService.getAccount(accountId);
    }

    @GetMapping("/search")
    public Page<AccountDto> search(AccountSearchDto searchDto, Pageable pageable) {
        return accountService.search(searchDto, pageable);
    }

    @PostMapping("/find")
    public List<AccountDto> find(@RequestBody List<String> accountsIds) {
        return accountService.find(accountsIds);
    }

    @GetMapping("/accountIds")
    public Page<AccountDto> getAccountsIds(@RequestParam("ids") List<String> ids, Pageable pageable) {
        return accountService.findAccountsByIds(ids, pageable);
    }

    @PutMapping("/block/{id}")
    public void blockAccount(@PathVariable("id") UUID accountId) {
        accountService.block(accountId);
    }

    @DeleteMapping("block/{id}")
    public void deleteAccount(@PathVariable("id") UUID accountId) {
        accountService.delete(accountId);
    }
}