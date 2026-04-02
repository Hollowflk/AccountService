package ru.skillbox.socialnetwork.account.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.account.kafka.KafkaProducer;
import ru.skillbox.socialnetwork.account.kafka.dto.BirthDayNotification;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SchedulerBirthDayService {

    private final AccountRepository repository;
    private final KafkaProducer kafkaProducer;

    @Scheduled(cron = "0 0 0 * * *", zone = "Europe/Moscow")
    public void sendNotification() {
        LocalDate today = LocalDate.now();
        List<Account> accountList = repository.findAllByBirthDate(today.getMonthValue(), today.getDayOfMonth());
        for (Account account : accountList) {
            BirthDayNotification birthDayNotification = new BirthDayNotification(
                    account.getId(),
                    account.getId(),
                    "FRIEND_BIRTHDAY",
                    "День рождения."
            );
            kafkaProducer.sendNotificationBirthDay(birthDayNotification);
        }
    }
}
