package ru.skillbox.socialnetwork.account.kafka;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.UUIDDeserializer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;

import ru.skillbox.socialnetwork.account.configuration.KafkaConfig;
import ru.skillbox.socialnetwork.account.dto.AccountDto;
import ru.skillbox.socialnetwork.account.kafka.dto.BirthDayNotification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@ActiveProfiles("kafkaProducerIntegrationTest")
@Testcontainers(disabledWithoutDocker = true)
@SpringJUnitConfig(classes = {
        KafkaConfig.class,
        KafkaProducer.class
})
class KafkaProducerIntegrationTest {

    @Autowired
    private KafkaProducer kafkaProducer;

    @Container
    static ConfluentKafkaContainer kafkaContainer = new ConfluentKafkaContainer("confluentinc/cp-kafka:8.1.0");

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
    }


    @Test
    @DisplayName("Отправка события и чтения из топика ACCOUNT_CHANGES_TOPIC.")
    void sendRegistrationEventToKafkaTest() {
        try (Consumer<UUID, AccountDto> consumer = createAccountChangesConsumer()) {
            consumer.subscribe(Collections.singleton(KafkaConfig.ACCOUNT_CHANGES_TOPIC));
            AccountDto dto = createAccountDto();
            kafkaProducer.sendRegistrationEventToKafka(dto);
            ConsumerRecord<UUID, AccountDto> record = KafkaTestUtils.getSingleRecord(consumer, KafkaConfig.ACCOUNT_CHANGES_TOPIC);

            AccountDto accountDtoFromKafka = record.value();

            assertThat(accountDtoFromKafka).isNotNull();
            assertThat(dto.getId()).isEqualTo(accountDtoFromKafka.getId());
            assertThat(dto.getFirstName()).isEqualTo(accountDtoFromKafka.getFirstName());
        }
    }

    @Test
    @DisplayName("Отправка события и чтения из топика NOTIFICATION_TOPIC.")
    void sendNotificationBirthDayTest() {
        try (Consumer<UUID, BirthDayNotification> consumer = createNotificationConsumer()) {
            UUID userId = UUID.randomUUID();
            BirthDayNotification birthDayNotification = new BirthDayNotification(
                    userId,
                    userId,
                    "FRIEND_BIRTHDAY",
                    "День рождения."
            );
            consumer.subscribe(Collections.singletonList(KafkaConfig.NOTIFICATION_TOPIC));
            kafkaProducer.sendNotificationBirthDay(birthDayNotification);
            ConsumerRecord<UUID, BirthDayNotification> record = KafkaTestUtils.getSingleRecord(consumer, KafkaConfig.NOTIFICATION_TOPIC);
            BirthDayNotification notificationFromKafka = record.value();

            assertThat(notificationFromKafka.userId()).isEqualTo(birthDayNotification.userId());
            assertThat(notificationFromKafka.authorId()).isEqualTo(birthDayNotification.authorId());
            assertThat(notificationFromKafka.notificationType()).isEqualTo(birthDayNotification.notificationType());

        }
    }

    private Consumer<UUID, AccountDto> createAccountChangesConsumer() {
        Map<String, Object> props = new HashMap<>();

        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaContainer.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, UUIDDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JacksonJsonDeserializer.class);

        props.put(JacksonJsonDeserializer.TRUSTED_PACKAGES, "ru.skillbox.socialnetwork.account.dto");
        props.put(JacksonJsonDeserializer.VALUE_DEFAULT_TYPE, AccountDto.class);
        props.put(JacksonJsonDeserializer.USE_TYPE_INFO_HEADERS, false);

        return new DefaultKafkaConsumerFactory<UUID, AccountDto>(props).createConsumer();
    }

    private Consumer<UUID, BirthDayNotification> createNotificationConsumer() {
        Map<String, Object> props = new HashMap<>();

        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaContainer.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, UUIDDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JacksonJsonDeserializer.class);

        props.put(JacksonJsonDeserializer.TRUSTED_PACKAGES, "ru.skillbox.socialnetwork.account.kafka.dto");
        props.put(JacksonJsonDeserializer.VALUE_DEFAULT_TYPE, BirthDayNotification.class);
        props.put(JacksonJsonDeserializer.USE_TYPE_INFO_HEADERS, false);

        return new DefaultKafkaConsumerFactory<UUID, BirthDayNotification>(props).createConsumer();
    }

    private AccountDto createAccountDto() {
        return AccountDto.builder()
                .id(UUID.randomUUID())
                .email("someEmail@mail.ru")
                .phone("somePhone")
                .photo("somePhoto")
                .profileCover("someProfileCover")
                .about("someAbout")
                .city("city")
                .country("country")
                .firstName("firstName")
                .lastName("lastName")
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
