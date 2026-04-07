package ru.skillbox.socialnetwork.account.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.skillbox.socialnetwork.account.kafka.KafkaProducer;
import ru.skillbox.socialnetwork.account.kafka.dto.BirthDayNotification;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SchedulerBirthDayServiceTest {

    @InjectMocks
    private SchedulerBirthDayService service;

    @Mock
    private AccountRepository repository;

    @Mock
    private KafkaProducer kafkaProducer;


    @Test
    void sendNotificationIfThereAreBirthday() {
        UUID userId = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();
        LocalDate today = LocalDate.now(ZoneId.of("Europe/Moscow"));
        Account account1 = createAccount(userId, LocalDate.of(1999, today.getMonthValue(), today.getDayOfMonth()));
        Account account2 = createAccount(userId2, LocalDate.of(2011, today.getMonthValue(), today.getDayOfMonth()));
        List<Account> accountList = List.of(account1, account2);

        ArgumentCaptor<BirthDayNotification> argumentCaptor = ArgumentCaptor.forClass(BirthDayNotification.class);

        when(repository.findAllByBirthDate(today.getMonthValue(), today.getDayOfMonth())).thenReturn(accountList);
        service.sendNotification();
        verify(kafkaProducer, times(2)).sendNotificationBirthDay(argumentCaptor.capture());
        verify(repository).findAllByBirthDate(today.getMonthValue(), today.getDayOfMonth());
        List<BirthDayNotification> birthDayNotifications = argumentCaptor.getAllValues();
        assertThat(birthDayNotifications.getFirst().notificationType()).isEqualTo("FRIEND_BIRTHDAY");
        assertThat(birthDayNotifications.getFirst().userId()).isEqualTo(userId);
        assertThat(birthDayNotifications.getLast().notificationType()).isEqualTo("FRIEND_BIRTHDAY");
        assertThat(birthDayNotifications.getLast().userId()).isEqualTo(userId2);
    }

    @Test
    void doNotSendNotificationIfThereAreNoBirthday() {
        List<Account> accountList = new ArrayList<>();
        LocalDate today = LocalDate.now(ZoneId.of("Europe/Moscow"));
        when(repository.findAllByBirthDate(today.getMonthValue(), today.getDayOfMonth())).thenReturn(accountList);
        service.sendNotification();
        verify(kafkaProducer, never()).sendNotificationBirthDay(any(BirthDayNotification.class));
        verify(repository).findAllByBirthDate(today.getMonthValue(), today.getDayOfMonth());
    }

    private Account createAccount(UUID userId, LocalDate birthday) {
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
        account.setBirthDate(birthday);
        account.setLastOnlineTime(LocalDateTime.now());
        account.setOnline(true);
        account.setBlocked(false);
        account.setDeleted(false);
        account.setPhotoName("somePhotoName");
        account.setUpdatedOn(LocalDateTime.now());
        account.setEmojiStatus("someEmoji");
        return account;
    }
}