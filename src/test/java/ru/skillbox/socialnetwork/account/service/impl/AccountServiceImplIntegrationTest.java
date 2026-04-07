package ru.skillbox.socialnetwork.account.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.event.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.kafka.KafkaProducer;
import ru.skillbox.socialnetwork.account.mapper.AccountMapper;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;
import ru.skillbox.socialnetwork.account.request.AccountUpdateRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
}
