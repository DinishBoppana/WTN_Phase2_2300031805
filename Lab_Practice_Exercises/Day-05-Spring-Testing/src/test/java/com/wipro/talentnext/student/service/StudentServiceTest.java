package com.wipro.talentnext.student.service;

import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.exception.StudentNotFoundException;
import com.wipro.talentnext.student.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock private StudentRepository studentRepository;
    @InjectMocks private StudentService studentService;
    private Student sampleStudent;

    @BeforeEach
    void setUp() {
        sampleStudent = new Student("Aarav Sharma", "CSE", "aarav@wipro.edu", 88.5);
        sampleStudent.setStudentID(1L);
    }

    @Test
    void testCreateStudent_Success() {
        when(studentRepository.save(any(Student.class))).thenReturn(sampleStudent);
        Student created = studentService.saveStudent(sampleStudent);
        assertNotNull(created);
        assertEquals("Aarav Sharma", created.getStudentName());
        verify(studentRepository, times(1)).save(sampleStudent);
    }

    @Test
    void testGetStudentById_Found() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        Student found = studentService.getStudentById(1L)
                .orElseThrow(() -> new StudentNotFoundException("Not found"));
        assertEquals("CSE", found.getDepartment());
        verify(studentRepository, times(1)).findById(1L);
    }

    @Test
    void testGetStudentById_NotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class, () ->
                studentService.getStudentById(99L)
                        .orElseThrow(() -> new StudentNotFoundException("Student not found: 99")));
        verify(studentRepository, times(1)).findById(99L);
    }

    @Test
    void testDeleteStudent_Success() {
        doNothing().when(studentRepository).deleteById(1L);
        studentService.deleteStudent(1L);
        verify(studentRepository, times(1)).deleteById(1L);
    }
}
