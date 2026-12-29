package com.wipro.talentnext.student.service;

import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student saveStudent(Student student) { return studentRepository.save(student); }
    public List<Student> getAllStudents() { return studentRepository.findAll(); }
    public Optional<Student> getStudentById(Long id) { return studentRepository.findById(id); }
    public void deleteStudent(Long id) { studentRepository.deleteById(id); }
    public List<Student> getByDepartment(String dept) { return studentRepository.findByDepartment(dept); }
    public List<Student> getByName(String name) { return studentRepository.findByStudentName(name); }
    public List<Student> getByMarksGreaterThan(Double marks) { return studentRepository.findByMarksGreaterThan(marks); }
}
