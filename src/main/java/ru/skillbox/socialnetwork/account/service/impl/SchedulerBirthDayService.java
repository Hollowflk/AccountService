package ru.skillbox.socialnetwork.account.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.account.kafka.KafkaProducer;
import ru.skillbox.socialnetwork.account.kafka.dto.BirthDayNotification;
import ru.skillbox.socialnetwork.account.model.Account;
import ru.skillbox.socialnetwork.account.repository.AccountRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerBirthDayService {

    private final AccountRepository repository;
    private final KafkaProducer kafkaProducer;

    @Scheduled(cron = "0 0 0 * * *", zone = "Europe/Moscow")
    public void sendNotification() {
        LocalDate today = LocalDate.now(ZoneId.of("Europe/Moscow"));
        List<Account> accountList = repository.findAllByBirthDate(today.getMonthValue(), today.getDayOfMonth());
        log.info("Сегодня день рождение у {} человек.", accountList.size());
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
