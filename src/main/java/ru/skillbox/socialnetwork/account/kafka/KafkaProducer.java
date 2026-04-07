package ru.skillbox.socialnetwork.account.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.account.configuration.KafkaConfig;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.kafka.dto.BirthDayNotification;

import java.util.UUID;

@Profile({"!serviceIntegrationTest", "kafkaProducerIntegrationTest"})
@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducer {

    private final KafkaTemplate<UUID, Object> kafkaTemplate;

    public void sendRegistrationEventToKafka(AccountDto dto) {
        kafkaTemplate.send(KafkaConfig.ACCOUNT_CHANGES_TOPIC, dto);
        log.info("Отправление account с id {} в тему {}", dto.getId(), KafkaConfig.ACCOUNT_CHANGES_TOPIC);
    }

    public void sendNotificationBirthDay(BirthDayNotification notificationDto) {
        kafkaTemplate.send(KafkaConfig.NOTIFICATION_TOPIC, notificationDto);
        log.info("У пользователя id: {} сегодня день рождения. Отправляю уведомление.", notificationDto.userId());
    }
}
