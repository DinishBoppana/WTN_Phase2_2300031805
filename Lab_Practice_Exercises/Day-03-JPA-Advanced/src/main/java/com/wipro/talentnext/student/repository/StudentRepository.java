package com.wipro.talentnext.student.repository;

import com.wipro.talentnext.student.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Page<Student> findByDepartment(String department, Pageable pageable);

    @Query("SELECT s FROM Student s WHERE s.marks BETWEEN :minMarks AND :maxMarks ORDER BY s.marks DESC")
    List<Student> findStudentsInMarksRange(@Param("minMarks") Double minMarks,
                                           @Param("maxMarks") Double maxMarks);

    @Query("SELECT s.department, COUNT(s), AVG(s.marks) FROM Student s GROUP BY s.department")
    List<Object[]> getDepartmentStatistics();

    @Query("SELECT s FROM Student s WHERE LOWER(s.studentName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Student> searchByNameKeyword(@Param("keyword") String keyword);

    @Query("SELECT s FROM Student s WHERE s.marks >= (SELECT AVG(st.marks) FROM Student st)")
    List<Student> findAboveAverageStudents();
}
