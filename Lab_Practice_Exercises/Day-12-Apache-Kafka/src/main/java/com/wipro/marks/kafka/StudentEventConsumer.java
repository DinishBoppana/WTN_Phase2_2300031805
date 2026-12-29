package com.wipro.marks.kafka;

import com.wipro.common.event.StudentRegisteredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class StudentEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(StudentEventConsumer.class);

    @KafkaListener(topics = "student-events", groupId = "marks-service-group")
    public void consumeStudentEvent(StudentRegisteredEvent event) {
        log.info("Received StudentRegisteredEvent: id={}, name={}, dept={}",
                event.getStudentId(), event.getStudentName(), event.getDepartment());
    }
}
