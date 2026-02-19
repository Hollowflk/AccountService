package ru.skillbox.socialnetwork.account.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.account.configuration.KafkaConfig;
import ru.skillbox.socialnetwork.account.dto.AccountDto;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducer {

    private final KafkaTemplate<UUID, AccountDto> kafkaTemplate;

    public void sendToKafka(AccountDto dto) {
        kafkaTemplate.send(KafkaConfig.ACCOUNT_CHANGES_TOPIC, dto);
        log.info("Отправление account с id {} в тему {}", dto.getId(), KafkaConfig.ACCOUNT_CHANGES_TOPIC);
    }

}
