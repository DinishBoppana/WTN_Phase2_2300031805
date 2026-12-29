package com.upms.student.service;

import com.upms.common.event.DomainEvent;
import com.upms.common.event.KafkaTopics;
import com.upms.common.filter.CorrelationIdFilter;
import com.upms.student.entity.Student;
import com.upms.student.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class StudentEvents {
    private static final Logger log = LoggerFactory.getLogger(StudentEvents.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final StudentRepository studentRepository;

    public StudentEvents(KafkaTemplate<String, Object> kafkaTemplate, StudentRepository studentRepository) {
        this.kafkaTemplate = kafkaTemplate;
        this.studentRepository = studentRepository;
    }

    public void publishProfileUpdated(Student s) {
        DomainEvent event = DomainEvent.of("STUDENT_PROFILE_UPDATED", "student-service",
                MDC.get(CorrelationIdFilter.CORRELATION_ID_KEY),
                Map.of(
                        "studentId", s.getId(),
                        "email", s.getEmail(),
                        "fullName", s.getFullName(),
                        "department", s.getDepartment(),
                        "cgpa", s.getCgpa(),
                        "activeBacklogs", s.getActiveBacklogs(),
                        "graduationYear", s.getGraduationYear()
                ));
        try {
            kafkaTemplate.send(KafkaTopics.STUDENT_PROFILE_UPDATED, String.valueOf(s.getId()), event);
        } catch (Exception ex) {
            log.warn("Kafka unavailable for student-profile-updated: {}", ex.getMessage());
        }
    }

    @KafkaListener(topics = KafkaTopics.USER_REGISTERED, groupId = "student-service-group")
    public void onUserRegistered(DomainEvent event) {
        try {
            Map<String, Object> p = event.getPayload();
            if (p == null || !"STUDENT".equals(String.valueOf(p.get("role")))) return;
            String email = String.valueOf(p.get("email")).toLowerCase();
            if (studentRepository.findByEmailIgnoreCase(email).isPresent()) return;
            Student s = new Student();
            Object uid = p.get("userId");
            if (uid instanceof Number n) s.setUserId(n.longValue());
            s.setEmail(email);
            s.setFullName(String.valueOf(p.getOrDefault("fullName", email)));
            s.setDepartment(String.valueOf(p.getOrDefault("department", "CSE")));
            s.setPhone(String.valueOf(p.getOrDefault("phone", "")));
            s.setPlacementStatus("UNPLACED");
            studentRepository.save(s);
            log.info("Auto-created student shell for {}", email);
        } catch (Exception ex) {
            log.error("Failed handling user-registered in student-service: {}", ex.getMessage());
        }
    }

    @KafkaListener(topics = KafkaTopics.STUDENT_SELECTED, groupId = "student-service-group")
    public void onStudentSelected(DomainEvent event) {
        try {
            Map<String, Object> p = event.getPayload();
            if (p == null) return;
            String email = String.valueOf(p.get("studentEmail"));
            studentRepository.findByEmailIgnoreCase(email).ifPresent(s -> {
                s.setPlacementStatus("PLACED");
                s.setPlacedCompany(String.valueOf(p.getOrDefault("companyName", "")));
                Object pkg = p.get("packageLpa");
                if (pkg instanceof Number n) s.setPlacedPackageLpa(n.doubleValue());
                studentRepository.save(s);
                log.info("Marked student {} as PLACED at {}", email, s.getPlacedCompany());
            });
        } catch (Exception ex) {
            log.error("Failed handling student-selected in student-service: {}", ex.getMessage());
        }
    }
}
