package ru.skillbox.socialnetwork.account.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.skillbox.socialnetwork.account.model.Account;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AccountRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:15");

    @Autowired
    AccountRepository repository;

    @Test
    @DisplayName("Сохранение аккаунта")
    void saveAccount() {
        Account account = Account.builder()
                .id(UUID.randomUUID())
                .email("test@mail.com")
                .phone("9999999999")
                .photo("testPhoto")
                .profileCover("testCover")
                .about("testAbout")
                .city("testCity")
                .country("testCountry")
                .firstName("testName")
                .lastName("testLastName")
                .regDate(LocalDateTime.now())
                .birthDate(LocalDate.of(2000, 1, 1))
                .lastOnlineTime(LocalDateTime.now().minusMinutes(5))
                .online(false)
                .blocked(false)
                .deleted(false)
                .createdOn(LocalDateTime.now())
                .updatedOn(null)
                .emojiStatus(")")
                .build();

        repository.save(account);
        List<Account> accountList = repository.findAll();
        assertThat(accountList).hasSize(4);
    }

    @Test
    @DisplayName("Поиск по id.")
    void findById() {
        UUID userId = UUID.fromString("834ebe3d-1824-464a-8346-dc73f8c62e07");
        Optional<Account> account = repository.findById(userId);
        assertThat(account).isPresent();
        assertThat(account.get().getId()).isEqualTo(userId);
        assertThat(account.get().getEmail()).isEqualTo("some@mail.ru");
    }

    @Test
    @DisplayName("Поиск всех аккаунтов.")
    void findAll() {
        List<Account> accounts = repository.findAll();
        assertThat(accounts.get(0).getId()).isEqualTo(UUID.fromString("834ebe3d-1824-464a-8346-dc73f8c62e07"));
        assertThat(accounts.get(1).getId()).isEqualTo(UUID.fromString("834ebe3d-1824-464a-8346-dc73f8c62e11"));
        assertThat(accounts.get(2).getId()).isEqualTo(UUID.fromString("834ebe5d-1824-464a-8346-dc73f8c62e07"));
    }


    @Test
    @DisplayName("Поиск по ids.")
    void findAllById() {
        List<UUID> uuids = List.of(UUID.fromString("834ebe3d-1824-464a-8346-dc73f8c62e07"),
                UUID.fromString("834ebe5d-1824-464a-8346-dc73f8c62e07"));

        List<Account> accounts = repository.findAllById(uuids);
        assertThat(accounts).hasSize(2);
        assertThat(accounts)
                .extracting(Account::getFirstName)
                .contains("Oleg");
    }

    @Test
    @DisplayName("Поиск по email.")
    void findByEmail() {
        Optional<Account> account = repository.findByEmail("some2@mail.ru");
        assertThat(account).isPresent();
        assertThat(account.get().getEmail()).isEqualTo("some2@mail.ru");
    }

    @Test
    @DisplayName("Поиск по дню рождению.")
    void findAllByBirthDate() {
        List<Account> accounts = repository.findAllByBirthDate(2, 11);
        assertThat(accounts)
                .extracting(Account::getId)
                .contains(UUID.fromString("834ebe3d-1824-464a-8346-dc73f8c62e07"));
    }
}
