package ru.skillbox.socialnetwork.account.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.skillbox.socialnetwork.account.dto.AccountByFilterDto;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.dto.AccountSearchDto;
import ru.skillbox.socialnetwork.account.event.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.mapper.AccountMapper;
import ru.skillbox.socialnetwork.account.model.Account;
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
    public ResponseEntity<AccountDto> getMe(@AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(mapper.toDto(accountService.getAccount(userId)));
    }

    @PutMapping("/me")
    public ResponseEntity<AccountDto> updateMe(@AuthenticationPrincipal UUID userId, @RequestBody AccountDto accountDto) {
        return ResponseEntity.ok(mapper.toDto(accountService.update(userId, accountDto)));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMe(@AuthenticationPrincipal UUID userId) {
        accountService.delete(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<AccountDto> createAccount(@RequestBody UserRegisteredEvent registeredEvent) {
        Account newAccount = accountService.createAccount(registeredEvent);
        return ResponseEntity.ok(mapper.toDto(newAccount));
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
    public ResponseEntity<AccountDto> getAccountById(@PathVariable("id") UUID accountId) {
        Account account = accountService.getAccount(accountId);
        return ResponseEntity.ok(mapper.toDto(account));
    }

    @GetMapping("/search")
    public Page<AccountDto> search(AccountSearchDto searchDto, Pageable pageable) {
        return accountService.search(searchDto, pageable);
    }

    @PostMapping("/find")
    public ResponseEntity<List<AccountDto>> find(@RequestBody List<String> accountsIds) {
        return ResponseEntity.ok(accountService.find(accountsIds));
    }

    @GetMapping("/accountIds")
    public Page<AccountDto> getAccountsIds(@RequestParam("ids") List<String> ids, Pageable pageable) {
        return accountService.findAccountsByIds(ids, pageable).map(mapper::toDto);
    }

    @PutMapping("/block/{id}")
    public ResponseEntity<Void> blockAccount(@PathVariable("id") UUID accountId) {
        accountService.block(accountId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("block/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable("id") UUID accountId) {
        accountService.delete(accountId);
        return ResponseEntity.noContent().build();
    }
}
