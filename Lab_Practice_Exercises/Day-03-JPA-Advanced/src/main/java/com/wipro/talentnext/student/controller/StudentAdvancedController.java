package com.wipro.talentnext.student.controller;

import com.wipro.talentnext.student.entity.Student;
import com.wipro.talentnext.student.repository.StudentRepository;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentAdvancedController {
    private final StudentRepository studentRepository;

    public StudentAdvancedController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping("/page")
    public ResponseEntity<Page<Student>> getStudentsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "studentName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return ResponseEntity.ok(studentRepository.findAll(PageRequest.of(page, size, sort)));
    }

    @GetMapping("/sorted/name")
    public List<Student> sortByName() {
        return studentRepository.findAll(Sort.by(Sort.Direction.ASC, "studentName"));
    }

    @GetMapping("/sorted/marks")
    public List<Student> sortByMarksDesc() {
        return studentRepository.findAll(Sort.by(Sort.Direction.DESC, "marks"));
    }

    @GetMapping("/department/{dept}")
    public Page<Student> getByDepartmentPaged(
            @PathVariable String dept,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return studentRepository.findByDepartment(dept, PageRequest.of(page, size, Sort.by("marks").descending()));
    }

    @GetMapping("/marks-range")
    public List<Student> getMarksRange(@RequestParam Double min, @RequestParam Double max) {
        return studentRepository.findStudentsInMarksRange(min, max);
    }

    @GetMapping("/stats/department")
    public List<Object[]> getDepartmentStats() {
        return studentRepository.getDepartmentStatistics();
    }

    @GetMapping("/above-average")
    public List<Student> getAboveAverage() {
        return studentRepository.findAboveAverageStudents();
    }
}
