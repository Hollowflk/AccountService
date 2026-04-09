package ru.skillbox.socialnetwork.account.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.dto.AccountSearchDto;
import ru.skillbox.socialnetwork.account.event.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.kafka.KafkaProducer;
import ru.skillbox.socialnetwork.account.mapper.AccountMapper;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;
import ru.skillbox.socialnetwork.account.request.AccountUpdateRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("serviceIntegrationTest")
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest()
class AccountServiceImplIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @Autowired
    private AccountServiceImpl service;

    @Autowired
    private AccountRepository repository;

    @Autowired
    private AccountMapper mapper;

    @MockitoBean
    private KafkaProducer kafkaProducer;

    @Test
    @DisplayName("Создание аккаунта. Если он не существовал ранее.")
    void createAccountIfAccountNotExistTest() {
        UserRegisteredEvent userRegisteredEvent = new UserRegisteredEvent(
                UUID.randomUUID(),
                "newAccountEmail@mail.ru",
                "newFirstName",
                "newLastName",
                LocalDateTime.now()
        );

        AccountDto result = service.createAccount(userRegisteredEvent);
        Account accountFromDb = repository.findById(userRegisteredEvent.userID()).orElseThrow();
        assertThat(result.getId()).isEqualTo(accountFromDb.getId());
        assertThat(result.getEmail()).isEqualTo(accountFromDb.getEmail());
        assertThat(result.getFirstName()).isEqualTo(accountFromDb.getFirstName());
        assertThat(result.getLastName()).isEqualTo(accountFromDb.getLastName());
        assertThat(accountFromDb.getRegDate())
                .isCloseTo(userRegisteredEvent.timeCreated(), within(1, ChronoUnit.MILLIS));
        assertTrue(repository.findByEmail(userRegisteredEvent.email()).isPresent());
    }

    @Test
    @DisplayName("Возврат аккаунта. Если он существовал ранее.")
    void returnAccountIfAccountExistTest() {
        UserRegisteredEvent userRegisteredEvent = new UserRegisteredEvent(
                UUID.randomUUID(),
                "newAccountEmail@mail.ru",
                "newFirstName",
                "newLastName",
                LocalDateTime.now()
        );
        Account account = mapper.toEntity(userRegisteredEvent);
        account.setRegDate(userRegisteredEvent.timeCreated());
        repository.save(account);
        account.setDeleted(true);
        repository.save(account);

        AccountDto result = service.createAccount(userRegisteredEvent);
        Account accountFromDb = repository.findById(userRegisteredEvent.userID()).orElseThrow();
        assertThat(result.getId()).isEqualTo(accountFromDb.getId());
        assertThat(result.getEmail()).isEqualTo(accountFromDb.getEmail());
        assertThat(result.getFirstName()).isEqualTo(accountFromDb.getFirstName());
        assertThat(result.getLastName()).isEqualTo(accountFromDb.getLastName());
        assertThat(accountFromDb.getRegDate())
                .isCloseTo(userRegisteredEvent.timeCreated(), within(1, ChronoUnit.MILLIS));
        assertTrue(repository.findByEmail(userRegisteredEvent.email()).isPresent());
    }

    @Test
    @DisplayName("Обновление аккаунта.")
    void updateTest() {
        UUID userId = UUID.fromString("834ebe3d-1824-464a-8346-dc73f8c62e11");
        AccountUpdateRequest updateRequest = new AccountUpdateRequest(
                "newAbout",
                LocalDate.of(2012, 12, 12),
                "newCity",
                "newCountry",
                "newEmoji",
                "newFirstName",
                "newLastName",
                "newPhone",
                "newPhoto",
                "newProfileCover"
        );

        AccountDto result = service.update(userId, updateRequest);
        Account accountFromDb = repository.findById(userId).orElseThrow();

        assertThat(result.getAbout()).isEqualTo(accountFromDb.getAbout());
        assertThat(result.getBirthDate()).isEqualTo(accountFromDb.getBirthDate());
        assertThat(result.getCity()).isEqualTo(accountFromDb.getCity());
        assertThat(result.getCountry()).isEqualTo(accountFromDb.getCountry());
        assertThat(result.getEmojiStatus()).isEqualTo(accountFromDb.getEmojiStatus());
        assertThat(result.getFirstName()).isEqualTo(accountFromDb.getFirstName());
        assertThat(result.getLastName()).isEqualTo(accountFromDb.getLastName());
        assertThat(result.getPhoto()).isEqualTo(accountFromDb.getPhoto());
        assertThat(result.getPhone()).isEqualTo(accountFromDb.getPhone());
        assertThat(result.getProfileCover()).isEqualTo(accountFromDb.getProfileCover());
    }

    @Test
    @DisplayName("Блокировка аккаунта.")
    void blockAccountTest() {
        UUID userId = UUID.fromString("834ebe3d-1824-464a-8346-dc73f8c62e11");
        Account account = repository.findById(userId).orElseThrow();
        assertThat(account.isBlocked()).isFalse();

        service.block(userId);
        account = repository.findById(userId).orElseThrow();

        assertThat(account.isBlocked()).isTrue();
    }

    @Test
    @DisplayName("Удаление аккаунта.")
    void deleteAccountTest() {
        UUID userId = UUID.fromString("834ebe3d-1824-464a-8346-dc73f8c62e11");
        Account account = repository.findById(userId).orElseThrow();
        assertThat(account.isDeleted()).isFalse();

        service.delete(userId);
        account = repository.findById(userId).orElseThrow();

        assertThat(account.isDeleted()).isTrue();
    }

    @Test
    @DisplayName("Поиск аккаунта. По имени.")
    void searchByNameTest() {
        String name = "Yan";
        AccountSearchDto searchDto = new AccountSearchDto();
        searchDto.setFirstName(name);
        searchDto.setDeleted(false);
        Pageable pageable = PageRequest.of(0, 10);

        Account account = createAccount("Evgen", "Evegenovich");
        repository.save(account);

        Page<AccountDto> result = service.search(searchDto, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().getFirstName()).isEqualTo(name);
    }

    @Test
    @DisplayName("Поиск аккаунта. По author.")
    void searchByAuthorTest() {
        String authorName = "Ivan";
        AccountSearchDto searchDto = new AccountSearchDto();
        searchDto.setAuthor(authorName);
        searchDto.setDeleted(false);
        Pageable pageable = PageRequest.of(0, 10);

        Page<AccountDto> result = service.search(searchDto, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().getFirstName()).isEqualTo(authorName);
    }

    @Test
    @DisplayName("Поиск аккаунтов по searchDto и сортировка.")
    void searchAllAccountBySearchDtoTest() {
        AccountSearchDto searchDto = new AccountSearchDto();
        Pageable pageable = PageRequest.of(0, 10);

        Account newAccount1 = createAccount("Jon", "Jones");
        newAccount1.setRegDate(LocalDateTime.of(LocalDate.of(2024, 3, 3), LocalTime.of(12, 12)));
        repository.save(newAccount1);

        Account newAccount2 = createAccount("Marry", "Crix");
        newAccount2.setRegDate(LocalDateTime.of(LocalDate.of(2025, 1, 8), LocalTime.of(18, 32)));
        repository.save(newAccount2);

        Account newAccount3 = createAccount("Havier", "Mortero");
        newAccount3.setRegDate(LocalDateTime.of(LocalDate.of(2022, 9, 23), LocalTime.of(2, 29)));
        repository.save(newAccount3);

        Page<AccountDto> result = service.search(searchDto, pageable);

        for (AccountDto dto : result) {
            System.out.println(dto.getRegDate());
        }

        assertThat(result.getPageable().getSort().isSorted()).isTrue();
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
}
