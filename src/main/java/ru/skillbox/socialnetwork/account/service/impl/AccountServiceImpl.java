package ru.skillbox.socialnetwork.account.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillbox.socialnetwork.account.dto.AccountByFilterDto;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.dto.AccountSearchDto;
import ru.skillbox.socialnetwork.account.event.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.exception.AccountNotFoundException;
import ru.skillbox.socialnetwork.account.kafka.KafkaProducer;
import ru.skillbox.socialnetwork.account.mapper.AccountMapper;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;
import ru.skillbox.socialnetwork.account.specification.AccountSpecification;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository repository;
    private final AccountMapper mapper;
    private final KafkaProducer kafkaProducer;

    @Override
    public Page<AccountDto> findAll(Pageable pageable) {
        log.info("Поиск всех аккаунтов.");
        Page<Account> accounts = repository.findAll(pageable);
        return accounts.map(mapper::toDto);
    }

    @Override
    public Page<AccountDto> findByFilter(AccountByFilterDto filterDto) {
        log.info("Поиск аккаунтов по фильтру.");
        Pageable pageable = PageRequest.of(filterDto.getPageNumber(), filterDto.getPageSize());
        AccountSearchDto searchDto = filterDto.getAccountSearchDto();
        Specification<Account> specification = createSpecification(searchDto);
        Page<Account> accounts = repository.findAll(specification, pageable);
        return accounts.map(mapper::toDto);
    }


    @Override
    public AccountDto getAccount(UUID id) {
        log.info("Поиск аккаунта с id {}", id);
        Account account = repository.findById(id).orElseThrow(
                () -> new AccountNotFoundException(MessageFormat.format("Аккаунт с таким id {0} не найден.", id))
        );
        return mapper.toDto(account);
    }

    @Override
    public Page<AccountDto> search(AccountSearchDto searchDto, Pageable pageable) {
        log.info("Поиск по searchDto.");
        Specification<Account> specification = createSpecification(searchDto);
        Page<Account> accounts = repository.findAll(specification, pageable);
        return accounts.map(mapper::toDto);
    }

    @Override
    public List<AccountDto> find(List<String> accountsIds) {
        log.info("Поиск аккаунтов с id: {}", accountsIds);
        List<UUID> uuids = accountsIds.stream()
                .map(UUID::fromString)
                .toList();
        List<Account> accounts = repository.findAllById(uuids);
        return accounts.stream().map(mapper::toDto).toList();
    }

    @Override
    public Page<AccountDto> findAccountsByIds(List<String> ids, Pageable pageable) {
        log.info("Поиск аккаунтов по id {}.", ids);
        List<UUID> uuids = ids.stream()
                .map(UUID::fromString)
                .toList();
        List<AccountDto> accounts = repository.findAllById(uuids)
                .stream()
                .map(mapper::toDto)
                .toList();
        return new PageImpl<>(accounts, pageable, accounts.size());
    }

    @Override
    @Transactional
    public AccountDto createAccount(UserRegisteredEvent registeredEvent) {
        Account newAccount = mapper.toEntity(registeredEvent);
        newAccount.setRegDate(registeredEvent.timeCreated());
        log.info("Новый аккаунт с id {} создан.", newAccount.getId());
        AccountDto dto = mapper.toDto(newAccount);
        repository.save(newAccount);
        kafkaProducer.sendToKafka(dto);
        return mapper.toDto(newAccount);
    }

    @Override
    @Transactional
    public AccountDto update(UUID userId, AccountDto dto) {
        Account updatedAccount = repository.findById(userId)
                .orElseThrow(() -> new AccountNotFoundException("Аккаунт не найден."));

        updatedAccount.setEmail(dto.getEmail());
        updatedAccount.setPhone(dto.getPhone());
        updatedAccount.setPhoto(dto.getPhoto());
        updatedAccount.setAbout(dto.getAbout());
        updatedAccount.setCity(dto.getCity());
        updatedAccount.setCountry(dto.getCountry());
        updatedAccount.setFirstName(dto.getFirstName());
        updatedAccount.setLastName(dto.getLastName());
        updatedAccount.setUpdatedOn(LocalDateTime.now());
        updatedAccount.setEmojiStatus(dto.getEmojiStatus());

        repository.save(updatedAccount);
        log.info("Аккаунт с id: {} обновлен.", userId);
        AccountDto accountDto = mapper.toDto(updatedAccount);
        kafkaProducer.sendToKafka(accountDto);
        return mapper.toDto(updatedAccount);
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
        AccountDto dto = mapper.toDto(account);
        kafkaProducer.sendToKafka(dto);
    }

    @Override
    @Transactional
    public void delete(UUID accountId) {
        Account account = repository.findById(accountId).orElseThrow(
                () -> new AccountNotFoundException(MessageFormat.format("Аккаунт с таким id {0} не найден.", accountId))
        );
        repository.delete(account);
        log.info("Аккаунт с id: {} удалён.", accountId);
        AccountDto dto = mapper.toDto(account);
        kafkaProducer.sendToKafka(dto);
    }

    private Specification<Account> createSpecification(AccountSearchDto searchDto) {
        return Specification
                .where(AccountSpecification.hasCity(searchDto.getCity()))
                .and(AccountSpecification.hasCountry(searchDto.getCountry()))
                .and(AccountSpecification.hasFirstName(searchDto.getFirstName()))
                .and(AccountSpecification.hasLastName(searchDto.getLastName()));
    }
}
