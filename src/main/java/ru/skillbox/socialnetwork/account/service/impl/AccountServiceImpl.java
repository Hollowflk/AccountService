package ru.skillbox.socialnetwork.account.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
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
import ru.skillbox.socialnetwork.account.request.AccountUpdateRequest;
import ru.skillbox.socialnetwork.account.specification.AccountSpecification;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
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
        Sort sort = pageable.getSort().and(Sort.by("regDate").descending());
        Pageable newPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sort);
        Specification<Account> specification = createSpecification(searchDto);
        Page<Account> accounts = repository.findAll(specification, newPageable);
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
        Optional<Account> accountIsExist = accountIsExist(registeredEvent);
        if (accountIsExist.isPresent()) {
            AccountDto dto = mapper.toDto(accountIsExist.get());
            kafkaProducer.sendRegistrationEventToKafka(dto);
            return dto;
        }

        Account newAccount = mapper.toEntity(registeredEvent);
        newAccount.setRegDate(registeredEvent.timeCreated());
        log.info("Новый аккаунт с id {} создан.", newAccount.getId());
        AccountDto dto = mapper.toDto(newAccount);
        repository.save(newAccount);
        kafkaProducer.sendRegistrationEventToKafka(dto);
        return dto;
    }

    @Override
    @Transactional
    public AccountDto update(UUID userId, AccountUpdateRequest updateRequest) {
        Account updatedAccount = repository.findById(userId)
                .orElseThrow(() -> new AccountNotFoundException("Аккаунт не найден."));

        if (updateRequest.phone() != null && !updateRequest.phone().isBlank()) {
            updatedAccount.setPhone(updateRequest.phone());
        }

        if (updateRequest.photo() != null && !updateRequest.photo().isBlank()) {
            updatedAccount.setPhoto(updateRequest.photo());
        }

        if (updateRequest.about() != null && !updateRequest.about().isBlank()) {
            updatedAccount.setAbout(updateRequest.about());
        }

        if (updateRequest.city() != null && !updateRequest.city().isBlank()) {
            updatedAccount.setCity(updateRequest.city());
        }

        if (updateRequest.country() != null && !updateRequest.country().isBlank()) {
            updatedAccount.setCountry(updateRequest.country());
        }

        if (updateRequest.firstName() != null && !updateRequest.firstName().isBlank()) {
            updatedAccount.setFirstName(updateRequest.firstName());
        }

        if (updateRequest.lastName() != null && !updateRequest.lastName().isBlank()) {
            updatedAccount.setLastName(updateRequest.lastName());
        }

        if (updateRequest.birthDate() != null) {
            updatedAccount.setBirthDate(updateRequest.birthDate());
        }

        if (updateRequest.emojiStatus() != null && !updateRequest.emojiStatus().isBlank()) {
            updatedAccount.setEmojiStatus(updateRequest.emojiStatus());
        }

        if (updateRequest.profileCover() != null && !updateRequest.profileCover().isBlank()) {
            updatedAccount.setProfileCover(updateRequest.profileCover());
        }

        updatedAccount.setUpdatedOn(LocalDateTime.now());

        log.info("Аккаунт с id: {} обновлен.", userId);
        AccountDto accountDto = mapper.toDto(updatedAccount);
        kafkaProducer.sendRegistrationEventToKafka(accountDto);
        return accountDto;
    }

    @Override
    @Transactional
    public void block(UUID accountId) {
        Account account = repository.findById(accountId).orElseThrow(
                () -> new AccountNotFoundException(MessageFormat.format("Аккаунт с таким id {0} не найден.", accountId))
        );
        account.setBlocked(true);
        log.info("Аккаунт с id {} заблокирован.", accountId);
        AccountDto dto = mapper.toDto(account);
        kafkaProducer.sendRegistrationEventToKafka(dto);
    }

    @Override
    @Transactional
    public void delete(UUID accountId) {
        Account account = repository.findById(accountId).orElseThrow(
                () -> new AccountNotFoundException(MessageFormat.format("Аккаунт с таким id {0} не найден.", accountId))
        );
        account.setDeleted(true);
        log.info("Аккаунт с id: {} удалён.", accountId);
        AccountDto dto = mapper.toDto(account);
        kafkaProducer.sendRegistrationEventToKafka(dto);
    }

    private Optional<Account> accountIsExist(UserRegisteredEvent event) {
        Optional<Account> optionalAccount = repository.findByEmail(event.email());
        if (optionalAccount.isPresent()) {
            Account oldAccount = optionalAccount.get();
            Account newAccount = Account.builder()
                    .id(event.userID())
                    .email(oldAccount.getEmail())
                    .phone(oldAccount.getPhone())
                    .photo(oldAccount.getPhoto())
                    .profileCover(oldAccount.getProfileCover())
                    .about(oldAccount.getAbout())
                    .city(oldAccount.getCity())
                    .country(oldAccount.getCountry())
                    .firstName(event.firstName())
                    .lastName(event.lastName())
                    .regDate(event.timeCreated())
                    .birthDate(oldAccount.getBirthDate())
                    .lastOnlineTime(LocalDateTime.now())
                    .online(false)
                    .blocked(oldAccount.isBlocked())
                    .deleted(false)
                    .photoName(oldAccount.getPhotoName())
                    .createdOn(oldAccount.getCreatedOn())
                    .updatedOn(LocalDateTime.now())
                    .emojiStatus(oldAccount.getEmojiStatus())
                    .build();

            repository.delete(oldAccount);
            repository.save(newAccount);

            return Optional.of(newAccount);
        }
        return Optional.empty();
    }

    @Override
    @Transactional
    public void save(Account account) {
        repository.save(account);
    }

    private Specification<Account> createSpecification(AccountSearchDto searchDto) {
        return Specification
                .where(AccountSpecification.hasCity(searchDto.getCity()))
                .and(AccountSpecification.hasCountry(searchDto.getCountry()))
                .and(AccountSpecification.hasFirstName(searchDto.getFirstName()))
                .and(AccountSpecification.hasLastName(searchDto.getLastName()))
                .and(AccountSpecification.hasAuthor(searchDto.getAuthor()))
                .and(AccountSpecification.isNonDeleted());
    }
}
