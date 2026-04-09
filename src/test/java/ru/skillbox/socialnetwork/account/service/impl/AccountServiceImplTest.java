package ru.skillbox.socialnetwork.account.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Slf4j
@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository repository;

    @Mock
    private AccountMapper mapper;

    @Mock
    private KafkaProducer kafkaProducer;

    @InjectMocks
    private AccountServiceImpl service;

    @Test
    @DisplayName("Поиск всех аккаунтов")
    void findAll() {
        Pageable pageable = PageRequest.of(0, 10);
        Account account = new Account();
        AccountDto accountDto = new AccountDto();
        Page<Account> accountPage = new PageImpl<>(List.of(account));

        when(repository.findAll(pageable)).thenReturn(accountPage);
        when(mapper.toDto(account)).thenReturn(accountDto);

        Page<AccountDto> result = service.findAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(accountDto, result.getContent().get(0));
        verify(repository, times(1)).findAll(pageable);
        verify(mapper, times(1)).toDto(any(Account.class));
    }

    @Test
    @DisplayName("Поиск по фильтру")
    void findByFilter() {
        AccountSearchDto accountSearchDto = new AccountSearchDto();
        accountSearchDto.setFirstName("Ivan");

        AccountByFilterDto accountByFilterDto = new AccountByFilterDto();
        accountByFilterDto.setAccountSearchDto(accountSearchDto);
        accountByFilterDto.setPageNumber(0);
        accountByFilterDto.setPageSize(10);

        Account account = new Account();
        account.setFirstName("Ivan");

        AccountDto accountDto = new AccountDto();
        accountDto.setFirstName(account.getFirstName());

        Pageable pageable = PageRequest.of(accountByFilterDto.getPageNumber(), accountByFilterDto.getPageSize());
        Page<Account> accounts = new PageImpl<>(List.of(account));

        when(repository.findAll(any(Specification.class), eq(pageable))).thenReturn(accounts);
        when(mapper.toDto(account)).thenReturn(accountDto);

        Page<AccountDto> result = service.findByFilter(accountByFilterDto);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Ivan", result.getContent().get(0).getFirstName());
    }

    @Test
    @DisplayName("Поиск аккаунта, если он существует")
    void getAccount_if_exist() {
        UUID id = UUID.randomUUID();
        Account account = new Account();
        account.setId(id);

        AccountDto dto = new AccountDto();
        dto.setId(account.getId());

        when(repository.findById(id)).thenReturn(Optional.of(account));
        when(mapper.toDto(any(Account.class))).thenReturn(dto);

        AccountDto result = service.getAccount(id);

        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(repository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Поиск аккаунта, если он не существует")
    void getAccount_if_not_exist() {
        UUID id = UUID.randomUUID();

        when(repository.findById(id)).thenReturn(Optional.empty());

        AccountNotFoundException exception = assertThrows(AccountNotFoundException.class, () -> {
            service.getAccount(id);
        });

        assertTrue(exception.getMessage().contains(id.toString()));
        verify(repository, times(1)).findById(id);
    }

    @Test
    @DisplayName("Поиск аккаунтов по ids и возврат dto.")
    void find() {
        String id1 = UUID.randomUUID().toString();
        String id2 = UUID.randomUUID().toString();
        List<String> ids = List.of(id1, id2);
        List<UUID> uuids = List.of(UUID.fromString(id1), UUID.fromString(id2));

        Account account1 = new Account();
        account1.setId(UUID.fromString(id1));
        Account account2 = new Account();
        account2.setId(UUID.fromString(id2));

        AccountDto dto1 = new AccountDto();
        dto1.setId(account1.getId());
        AccountDto dto2 = new AccountDto();
        dto2.setId(account2.getId());

        when(repository.findAllById(anyList())).thenReturn(List.of(account1, account2));
        when(mapper.toDto(account1)).thenReturn(dto1);
        when(mapper.toDto(account2)).thenReturn(dto2);

        List<AccountDto> result = service.find(ids);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(UUID.fromString(id1), result.get(0).getId());
        assertEquals(UUID.fromString(id2), result.get(1).getId());

        verify(repository).findAllById(uuids);
        verify(mapper, times(2)).toDto(any(Account.class));
    }

    @Test
    @DisplayName("Поиск аккаунтов по ids")
    void findAccountsByIds() {
        String id1 = UUID.randomUUID().toString();
        String id2 = UUID.randomUUID().toString();
        List<String> ids = List.of(id1, id2);
        List<UUID> uuids = ids.stream().map(UUID::fromString).toList();
        Pageable pageable = PageRequest.of(0, 10);

        Account account1 = new Account();
        account1.setId(UUID.fromString(id1));
        Account account2 = new Account();
        account2.setId(UUID.fromString(id2));

        AccountDto accountDto1 = new AccountDto();
        accountDto1.setId(account1.getId());
        AccountDto accountDto2 = new AccountDto();
        accountDto2.setId(account2.getId());

        when(repository.findAllById(uuids)).thenReturn(List.of(account1, account2));
        when(mapper.toDto(account1)).thenReturn(accountDto1);
        when(mapper.toDto(account2)).thenReturn(accountDto2);

        Page<AccountDto> result = service.findAccountsByIds(ids, pageable);

        verify(repository).findAllById(uuids);
        assertNotNull(result);
        assertEquals(2, result.stream().toList().size());
        assertEquals(UUID.fromString(id1), result.getContent().get(0).getId());
        assertEquals(UUID.fromString(id2), result.getContent().get(1).getId());
    }

    @Test
    @DisplayName("Создание аккаунта")
    void createAccount() {
        UUID userID = UUID.randomUUID();
        UserRegisteredEvent registeredEvent = new UserRegisteredEvent(userID, "Some@mail.ru", "Ivan", "Ivanov", LocalDateTime.now());

        Account account = new Account();
        account.setId(registeredEvent.userID());
        account.setEmail(registeredEvent.email());
        account.setFirstName(registeredEvent.firstName());
        account.setLastName(registeredEvent.lastName());
        account.setCreatedOn(registeredEvent.timeCreated());

        AccountDto dto = new AccountDto();
        dto.setId(account.getId());
        dto.setEmail(account.getEmail());
        dto.setFirstName(account.getFirstName());
        dto.setLastName(account.getLastName());
        dto.setCreatedOn(account.getCreatedOn());

        when(mapper.toEntity(registeredEvent)).thenReturn(account);
        when(mapper.toDto(any(Account.class))).thenReturn(dto);
        when(repository.findByEmail(registeredEvent.email())).thenReturn(Optional.empty());
        when(repository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        AccountDto result = service.createAccount(registeredEvent);

        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        verify(repository).save(accountCaptor.capture());
        Account savedAccount = accountCaptor.getValue();

        assertNotNull(savedAccount.getId());
        assertEquals("Some@mail.ru", savedAccount.getEmail());
        assertEquals("Ivan", result.getFirstName());
        assertEquals("Ivanov", result.getLastName());
        assertNotNull(savedAccount.getRegDate());
        assertEquals(dto, result);
    }

    @Test
    @DisplayName("Блокировка аккаунта, если он существует")
    void block_if_account_exist() {
        UUID id = UUID.randomUUID();
        Account account = new Account();
        account.setId(id);
        account.setBlocked(false);

        when(repository.findById(id)).thenReturn(Optional.of(account));
        when(mapper.toDto(account)).thenReturn(any(AccountDto.class));
        service.block(id);

        verify(repository, times(1)).findById(id);
        assertTrue(account.isBlocked());
    }

    @Test
    @DisplayName("Блокировка аккаунта, если он не существует")
    void block_if_account_not_exist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(AccountNotFoundException.class, () -> service.block(id));
        verify(repository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Удаление аккаунта, если он существует")
    void delete_if_account_exist() {
        UUID id = UUID.randomUUID();
        Account account = new Account();
        account.setId(id);

        when(repository.findById(id)).thenReturn(Optional.of(account));
        service.delete(id);
        assertThat(account.isDeleted()).isTrue();
    }

    @Test
    @DisplayName("Удаление аккаунта, если он не существует")
    void delete_if_account_not_exist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(AccountNotFoundException.class, () -> service.delete(id));
        verify(repository, never()).delete(any(Account.class));
    }

    @Test
    @DisplayName("Поиск аккаунта")
    void search() {
        AccountSearchDto searchDto = new AccountSearchDto();
        searchDto.setFirstName("Ivan");
        Pageable pageable = PageRequest.of(0, 10);

        Account account = createAccount("Ivan", "Ivanovich");
        AccountDto accountDto = createAccountDto("Ivan", "Ivanovich");
        Page<Account> accountPage = new PageImpl<>(List.of(account));

        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(accountPage);
        when(mapper.toDto(account)).thenReturn(accountDto);

        Page<AccountDto> result = service.search(searchDto, pageable);
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(accountDto, result.getContent().getFirst());
        assertThat(result.getContent().getFirst().getFirstName()).isEqualTo("Ivan");

        verify(repository).findAll(any(Specification.class), any(Pageable.class));
        verify(mapper).toDto(any(Account.class));
    }


    @Test
    @DisplayName("Обновление аккаунта, поля пустые.")
    void updateAccountFilesBlank() {
        UUID userId = UUID.randomUUID();

        Account account = new Account();
        account.setId(userId);
        account.setEmail("SomeDto@mail.ru");
        account.setPhone("888888");
        account.setPhoto("someDtoPhoto");
        account.setProfileCover("cover");
        account.setAbout("aboutDto");
        account.setCity("someDTOCity");
        account.setCountry("someDtoCountry");
        account.setFirstName("someDtoName");
        account.setLastName("someDtoLastName");
        account.setRegDate(LocalDateTime.now().minusDays(3));
        account.setBirthDate(LocalDate.of(1999, 1, 1));
        account.setLastOnlineTime(LocalDateTime.now());
        account.setOnline(true);
        account.setBlocked(false);
        account.setDeleted(false);
        account.setPhotoName("somePhotoName");
        account.setUpdatedOn(LocalDateTime.now());
        account.setEmojiStatus("someEmoji");

        AccountUpdateRequest updateRequest = new AccountUpdateRequest(
                "",
                LocalDate.of(1999, 3, 3),
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                ""
        );

        AccountDto dto = new AccountDto();
        when(repository.findById(any(UUID.class))).thenReturn(Optional.of(account));
        when(mapper.toDto(account)).thenReturn(dto);
        AccountDto accountDto = service.update(userId, updateRequest);

        assertThat(account.getAbout()).isEqualTo("aboutDto");
        assertThat(account.getBirthDate()).isEqualTo(LocalDate.of(1999, 3, 3));
        assertThat(account.getCity()).isEqualTo("someDTOCity");
        assertThat(account.getCountry()).isEqualTo("someDtoCountry");
        assertThat(account.getFirstName()).isEqualTo("someDtoName");
        assertThat(account.getLastName()).isEqualTo("someDtoLastName");
        assertThat(account.getPhone()).isEqualTo("888888");
        assertThat(account.getPhoto()).isEqualTo("someDtoPhoto");
    }

    @Test
    @DisplayName("Обновление аккаунта, поля не пустые.")
    void updateAccountFieldsNotBlank() {
        UUID userId = UUID.randomUUID();

        Account account = new Account();
        account.setId(userId);
        account.setEmail("SomeDto@mail.ru");
        account.setPhone("888888");
        account.setPhoto("someDtoPhoto");
        account.setProfileCover("cover");
        account.setAbout("aboutDto");
        account.setCity("someDTOCity");
        account.setCountry("someDtoCountry");
        account.setFirstName("someDtoName");
        account.setLastName("someDtoLastName");
        account.setRegDate(LocalDateTime.now().minusDays(3));
        account.setBirthDate(LocalDate.of(1999, 1, 1));
        account.setLastOnlineTime(LocalDateTime.now());
        account.setOnline(true);
        account.setBlocked(false);
        account.setDeleted(false);
        account.setPhotoName("somePhotoName");
        account.setUpdatedOn(LocalDateTime.now());
        account.setEmojiStatus("someEmoji");

        AccountUpdateRequest updateRequest = new AccountUpdateRequest(
                "new about",
                LocalDate.of(1999, 3, 3),
                "Moscow",
                "Russia",
                ")",
                "Test",
                "Test",
                "39729384817",
                "newPhoto",
                "src/newCover"
        );

        AccountDto dto = new AccountDto();
        when(repository.findById(any(UUID.class))).thenReturn(Optional.of(account));
        when(mapper.toDto(account)).thenReturn(dto);
        AccountDto accountDto = service.update(userId, updateRequest);

        assertThat(account.getAbout()).isEqualTo("new about");
        assertThat(account.getBirthDate()).isEqualTo(LocalDate.of(1999, 3, 3));
        assertThat(account.getCity()).isEqualTo("Moscow");
        assertThat(account.getCountry()).isEqualTo("Russia");
        assertThat(account.getFirstName()).isEqualTo("Test");
        assertThat(account.getLastName()).isEqualTo("Test");
        assertThat(account.getPhone()).isEqualTo("39729384817");
        assertThat(account.getPhoto()).isEqualTo("newPhoto");
    }

    @Test
    @DisplayName("Обновление аккаунта, поля null.")
    void updateAccountFieldsNull() {
        AccountUpdateRequest updateRequest = new AccountUpdateRequest(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );

        UUID userId = UUID.randomUUID();

        Account account = new Account();
        account.setId(userId);
        account.setEmail("SomeDto@mail.ru");
        account.setPhone("888888");
        account.setPhoto("someDtoPhoto");
        account.setProfileCover("cover");
        account.setAbout("aboutDto");
        account.setCity("someDTOCity");
        account.setCountry("someDtoCountry");
        account.setFirstName("someDtoName");
        account.setLastName("someDtoLastName");
        account.setRegDate(LocalDateTime.now().minusDays(3));
        account.setBirthDate(LocalDate.of(1999, 1, 1));
        account.setLastOnlineTime(LocalDateTime.now());
        account.setOnline(true);
        account.setBlocked(false);
        account.setDeleted(false);
        account.setPhotoName("somePhotoName");
        account.setUpdatedOn(LocalDateTime.now());
        account.setEmojiStatus("someEmoji");

        AccountDto dto = new AccountDto();
        when(repository.findById(any(UUID.class))).thenReturn(Optional.of(account));
        when(mapper.toDto(account)).thenReturn(dto);
        AccountDto accountDto = service.update(userId, updateRequest);

        assertThat(account.getAbout()).isEqualTo("aboutDto");
        assertThat(account.getBirthDate()).isEqualTo(LocalDate.of(1999, 1, 1));
        assertThat(account.getCity()).isEqualTo("someDTOCity");
        assertThat(account.getCountry()).isEqualTo("someDtoCountry");
        assertThat(account.getFirstName()).isEqualTo("someDtoName");
        assertThat(account.getLastName()).isEqualTo("someDtoLastName");
        assertThat(account.getPhone()).isEqualTo("888888");
        assertThat(account.getPhoto()).isEqualTo("someDtoPhoto");
    }

    @Test
    @DisplayName("Обновление аккаунта, если аккаунт не существует")
    void updateAccountIfAccountNotExist() {

        AccountUpdateRequest updateRequest = new AccountUpdateRequest(
                "Something",
                LocalDate.of(2000, 1, 1),
                "Moscow",
                "Russia",
                ")",
                "TestName",
                "TestLastName",
                "79999999999",
                "src/dsds.jpg",
                "src/sds"
        );

        AccountDto dto = new AccountDto();
        dto.setEmail("SomeDto@mail.ru");
        dto.setPhone("888888");
        dto.setPhoto("someDtoPhoto");
        dto.setAbout("aboutDto");
        dto.setCity("someDTOCity");
        dto.setCountry("someDtoCountry");
        dto.setFirstName("someDtoName");
        dto.setLastName("someDtoLastName");
        dto.setLastOnlineTime(LocalDateTime.now());
        dto.setPhotoName("somePhotoName");
        dto.setUpdatedOn(LocalDateTime.now());
        dto.setEmojiStatus("someEmoji");

        UUID userId = UUID.randomUUID();
        when(repository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(AccountNotFoundException.class, () -> service.update(userId, updateRequest));
    }

    @Test
    @DisplayName("Возврат ранее зарегистрированного пользователя.")
    void accountExist() {
        UUID userId = UUID.randomUUID();
        String email = "some@mail.ru";

        UserRegisteredEvent registeredEvent = new UserRegisteredEvent(
                userId,
                email,
                "someDtoName",
                "someDtoLastName",
                LocalDateTime.now()
        );

        Account oldAccount = new Account();
        oldAccount.setId(userId);
        oldAccount.setEmail(email);
        oldAccount.setPhone("888888");
        oldAccount.setPhoto("someDtoPhoto");
        oldAccount.setProfileCover("cover");
        oldAccount.setAbout("aboutDto");
        oldAccount.setCity("someDTOCity");
        oldAccount.setCountry("someDtoCountry");
        oldAccount.setFirstName("someDtoName");
        oldAccount.setLastName("someDtoLastName");
        oldAccount.setRegDate(LocalDateTime.now().minusDays(3));
        oldAccount.setBirthDate(LocalDate.of(1999, 1, 1));
        oldAccount.setLastOnlineTime(LocalDateTime.now());
        oldAccount.setOnline(true);
        oldAccount.setBlocked(false);
        oldAccount.setDeleted(true);
        oldAccount.setPhotoName("somePhotoName");
        oldAccount.setUpdatedOn(LocalDateTime.now());
        oldAccount.setEmojiStatus("someEmoji");

        AccountDto dto = AccountDto.builder()
                .id(registeredEvent.userID())
                .email(oldAccount.getEmail())
                .phone(oldAccount.getPhone())
                .photo(oldAccount.getPhoto())
                .profileCover(oldAccount.getProfileCover())
                .about(oldAccount.getAbout())
                .city(oldAccount.getCity())
                .country(oldAccount.getCountry())
                .firstName(registeredEvent.firstName())
                .lastName(registeredEvent.lastName())
                .regDate(oldAccount.getRegDate())
                .birthDate(oldAccount.getBirthDate())
                .lastOnlineTime(oldAccount.getLastOnlineTime())
                .online(false)
                .blocked(oldAccount.isBlocked())
                .deleted(false)
                .photoName(oldAccount.getPhotoName())
                .createdOn(oldAccount.getCreatedOn())
                .updatedOn(oldAccount.getUpdatedOn())
                .build();

        when(mapper.toDto(any(Account.class))).thenReturn(dto);
        when(repository.findByEmail(email)).thenReturn(Optional.of(oldAccount));

        AccountDto result = service.createAccount(registeredEvent);

        assertThat(result.getId()).isEqualTo(registeredEvent.userID());
        assertThat(result.getEmail()).isEqualTo(registeredEvent.email());
        assertThat(result.isDeleted()).isFalse();
        assertThat(result.getPhone()).isEqualTo(oldAccount.getPhone());

        ArgumentCaptor<Account> argument = ArgumentCaptor.forClass(Account.class);

        verify(repository, times(1)).delete(any(Account.class));
        verify(repository, times(1)).save(argument.capture());

        assertThat(argument.getValue().getId()).isEqualTo(registeredEvent.userID());
        assertThat(argument.getValue().getEmail()).isEqualTo(registeredEvent.email());
        assertThat(argument.getValue().getFirstName()).isEqualTo(result.getFirstName());
    }

    private AccountDto createAccountDto(String name, String lastName) {
        return AccountDto.builder()
                .id(UUID.randomUUID())
                .email("someEmail@mail.ru")
                .phone("somePhone")
                .photo("somePhoto")
                .profileCover("someProfileCover")
                .about("someAbout")
                .city("city")
                .country("country")
                .firstName(name)
                .lastName(lastName)
                .regDate(LocalDateTime.now())
                .birthDate(LocalDate.of(2012, 12, 12))
                .lastOnlineTime(LocalDateTime.now().minusMinutes(2))
                .online(false)
                .blocked(false)
                .deleted(false)
                .photoName("photoName")
                .createdOn(LocalDateTime.now())
                .updatedOn(LocalDateTime.now())
                .emojiStatus("status")
                .build();
    }

    private Account createAccount(String name, String lastName) {
        return Account.builder()
                .id(UUID.randomUUID())
                .email("someEmail@mail.ru")
                .phone("somePhone")
                .photo("somePhoto")
                .profileCover("someProfileCover")
                .about("someAbout")
                .city("city")
                .country("country")
                .firstName(name)
                .lastName(lastName)
                .regDate(LocalDateTime.now())
                .birthDate(LocalDate.of(2012, 12, 12))
                .lastOnlineTime(LocalDateTime.now().minusMinutes(2))
                .online(false)
                .blocked(false)
                .deleted(false)
                .photoName("photoName")
                .createdOn(LocalDateTime.now())
                .updatedOn(LocalDateTime.now())
                .emojiStatus("status")
                .build();
    }

    private AccountDto mapToDto(Account account) {
        return AccountDto.builder()
                .id(account.getId())
                .email(account.getEmail())
                .phone(account.getPhone())
                .photo(account.getPhoto())
                .profileCover(account.getProfileCover())
                .about(account.getAbout())
                .city(account.getCity())
                .country(account.getCountry())
                .firstName(account.getFirstName())
                .lastName(account.getLastName())
                .regDate(account.getRegDate())
                .birthDate(account.getBirthDate())
                .lastOnlineTime(account.getLastOnlineTime())
                .online(account.isOnline())
                .blocked(account.isBlocked())
                .deleted(account.isDeleted())
                .photoName(account.getPhotoName())
                .createdOn(account.getCreatedOn())
                .updatedOn(account.getUpdatedOn())
                .emojiStatus(account.getEmojiStatus())
                .build();
    }
}