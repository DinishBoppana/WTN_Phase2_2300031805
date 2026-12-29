package com.wipro.student.service;

import com.wipro.student.client.CourseClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StudentCourseFacade {
    private final CourseClient courseClient;

    public StudentCourseFacade(CourseClient courseClient) {
        this.courseClient = courseClient;
    }

    @CircuitBreaker(name = "courseServiceCB", fallbackMethod = "courseFallback")
    public List<Map<String, Object>> fetchAvailableCourses() {
        return courseClient.getAllCourses();
    }

    public List<Map<String, Object>> courseFallback(Throwable ex) {
        return List.of(Map.of(
                "courseId", 0,
                "courseCode", "N/A",
                "courseName", "Course Service temporarily unavailable (Fallback Response)",
                "credits", 0
        ));
    }
}
