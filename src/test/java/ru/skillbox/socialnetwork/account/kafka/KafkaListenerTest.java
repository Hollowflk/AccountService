package ru.skillbox.socialnetwork.account.kafka;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;
import ru.skillbox.socialnetwork.account.configuration.KafkaConfig;
import ru.skillbox.socialnetwork.account.event.UserRegisteredEvent;
import ru.skillbox.socialnetwork.account.service.impl.AccountService;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static org.mockito.Mockito.*;

@ActiveProfiles("kafkaListenerIntegrationTest")
@Testcontainers(disabledWithoutDocker = true)
@SpringJUnitConfig(classes = {
        KafkaConfig.class,
        RegistrationListener.class
})
class KafkaListenerTest {

    @MockitoBean
    private AccountService accountService;

    @Autowired
    private KafkaTemplate<UUID, Object> kafkaTemplate;

    @Autowired
    private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

    @Container
    static ConfluentKafkaContainer kafkaContainer = new ConfluentKafkaContainer("confluentinc/cp-kafka:8.1.0");

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
    }

    @Test
    @DisplayName("Чтение из топика.")
    void listenTopicTest() throws ExecutionException, InterruptedException {
        for (MessageListenerContainer container : kafkaListenerEndpointRegistry.getListenerContainers()) {
            ContainerTestUtils.waitForAssignment(container, 1);
        }
        UserRegisteredEvent userRegisteredEvent = new UserRegisteredEvent(
                UUID.randomUUID(),
                "email@mail.ru",
                "firstName",
                "lastName",
                LocalDateTime.now()
        );
        kafkaTemplate.send(KafkaConfig.USER_REGISTERED_TOPIC, userRegisteredEvent).get();
        verify(accountService, timeout(5000).times(1)).createAccount(userRegisteredEvent);
    }
}
