package com.wipro.student.kafka;

import com.wipro.common.event.StudentRegisteredEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class StudentEventProducer {
    private static final String TOPIC = "student-events";
    private final KafkaTemplate<String, StudentRegisteredEvent> kafkaTemplate;

    public StudentEventProducer(KafkaTemplate<String, StudentRegisteredEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishStudentRegistered(StudentRegisteredEvent event) {
        kafkaTemplate.send(TOPIC, String.valueOf(event.getStudentId()), event);
    }
}
