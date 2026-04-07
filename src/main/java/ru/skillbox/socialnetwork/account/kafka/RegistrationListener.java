package ru.skillbox.socialnetwork.account.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.account.configuration.KafkaConfig;
import ru.skillbox.socialnetwork.account.event.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.service.impl.AccountService;

@Profile({"!serviceIntegrationTest", "kafkaListenerIntegrationTestIntegrationTest"})
@Service
@Slf4j
@RequiredArgsConstructor
public class RegistrationListener {

    private final AccountService service;

    @KafkaListener(
            topics = KafkaConfig.USER_REGISTERED_TOPIC,
            containerFactory = "uuidUserRegisteredEventConcurrentKafkaListenerContainerFactory"
    )
    public void handleRegistration(UserRegisteredEvent event) {
        log.info("Чтение из kafka события {}", event);
        service.createAccount(event);
    }
}
