package com.wipro.talentnext.student.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private StudentRepository studentRepository;

    @Test
    void shouldReturnAllStudents() throws Exception {
        Student s = new Student("Priya Nair", "ECE", "priya@wipro.edu", 92.0);
        s.setStudentID(1L);
        when(studentRepository.findAll()).thenReturn(List.of(s));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Priya Nair"));
    }

    @Test
    void shouldCreateStudent() throws Exception {
        Student s = new Student("Kiran Rao", "IT", "kiran@wipro.edu", 85.0);
        s.setStudentID(2L);
        when(studentRepository.save(any(Student.class))).thenReturn(s);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(s)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentID").value(2));
    }

    @Test
    void shouldReturn404WhenStudentMissing() throws Exception {
        when(studentRepository.findById(404L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/students/404")).andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteStudent() throws Exception {
        when(studentRepository.existsById(1L)).thenReturn(true);
        mockMvc.perform(delete("/students/1")).andExpect(status().isNoContent());
    }
}
