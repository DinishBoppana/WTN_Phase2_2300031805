package com.upms.auth.service;

import com.upms.common.event.DomainEvent;
import com.upms.common.filter.CorrelationIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AuthEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(AuthEventPublisher.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AuthEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(String topic, String key, String eventType, Map<String, Object> payload) {
        DomainEvent event = DomainEvent.of(eventType, "auth-service", MDC.get(CorrelationIdFilter.CORRELATION_ID_KEY), payload);
        try {
            kafkaTemplate.send(topic, key, event).whenComplete((res, ex) -> {
                if (ex != null) {
                    log.warn("Kafka publish failed for topic={} eventType={}: {}", topic, eventType, ex.getMessage());
                } else {
                    log.info("Published Kafka event topic={} key={} eventId={}", topic, key, event.getEventId());
                }
            });
        } catch (Exception ex) {
            log.warn("Kafka unavailable while publishing to topic={}: {}", topic, ex.getMessage());
        }
    }
}
