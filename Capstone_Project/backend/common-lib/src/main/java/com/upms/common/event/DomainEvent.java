package com.upms.common.event;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class DomainEvent {
    private String eventId;
    private String eventType;
    private String sourceService;
    private String correlationId;
    private Instant occurredAt;
    private Map<String, Object> payload;

    public DomainEvent() {}

    public DomainEvent(String eventType, String sourceService, String correlationId, Map<String, Object> payload) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = eventType;
        this.sourceService = sourceService;
        this.correlationId = correlationId;
        this.occurredAt = Instant.now();
        this.payload = payload;
    }

    public static DomainEvent of(String eventType, String sourceService, String correlationId, Map<String, Object> payload) {
        return new DomainEvent(eventType, sourceService, correlationId, payload);
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getSourceService() { return sourceService; }
    public void setSourceService(String sourceService) { this.sourceService = sourceService; }
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
    public Map<String, Object> getPayload() { return payload; }
    public void setPayload(Map<String, Object> payload) { this.payload = payload; }
}
