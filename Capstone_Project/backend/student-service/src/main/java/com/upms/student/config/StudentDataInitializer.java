package com.upms.student.config;

import com.upms.student.entity.AcademicRecord;
import com.upms.student.entity.Student;
import com.upms.student.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StudentDataInitializer implements CommandLineRunner {
    private final StudentRepository repo;
    private final boolean seedEnabled;

    public StudentDataInitializer(StudentRepository repo, @Value("${upms.seed.enabled:true}") boolean seedEnabled) {
        this.repo = repo;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled || repo.count() > 0) return;

        seed(5L, "aarav.sharma@upms.edu", "Aarav Sharma", "UPMS2027CS001", "CSE", "Computer Science & Engg",
                2027, 8.92, 94.2, 92.6, 0, "Java, Spring Boot, React, TypeScript, MySQL, Docker, Kafka",
                "AWS Cloud Practitioner, Oracle Java SE 17", "UNPLACED", null, null, 8.7, 9.0, 9.1);
        seed(6L, "priya.patel@upms.edu", "Priya Patel", "UPMS2027IT014", "IT", "Information Technology",
                2027, 8.45, 91.0, 89.4, 0, "Python, FastAPI, React, PostgreSQL, Kubernetes, Data Structures",
                "Google Associate Cloud Engineer", "PLACED", "CloudScale Systems", 16.5, 8.2, 8.5, 8.7);
        seed(7L, "karthik.reddy@upms.edu", "Karthik Reddy", "UPMS2027EC022", "ECE", "Electronics & Communication",
                2027, 6.42, 83.5, 80.2, 1, "C++, Embedded C, Verilog, MATLAB, Python",
                "NPTEL Embedded Systems", "UNPLACED", null, null, 6.6, 6.2, 6.4);
        seed(8L, "diya.menon@upms.edu", "Diya Menon", "UPMS2027AI007", "AIDS", "AI & Data Science",
                2027, 9.21, 96.4, 95.1, 0, "Python, PyTorch, TensorFlow, SQL, Apache Spark, LangChain",
                "DeepLearning.AI ML Specialization, Azure AI-900", "PLACED", "TechCorp Global", 22.0, 9.1, 9.3, 9.2);
    }

    private void seed(Long userId, String email, String name, String roll, String dept, String branch,
                      int year, double cgpa, double tenth, double twelfth, int backlogs,
                      String skills, String certs, String status, String company, Double pkg,
                      double s1, double s2, double s3) {
        Student s = new Student();
        s.setUserId(userId);
        s.setEmail(email);
        s.setFullName(name);
        s.setRollNumber(roll);
        s.setDepartment(dept);
        s.setBranch(branch);
        s.setGraduationYear(year);
        s.setCgpa(cgpa);
        s.setTenthPercent(tenth);
        s.setTwelfthPercent(twelfth);
        s.setActiveBacklogs(backlogs);
        s.setHistoryOfBacklogs(backlogs);
        s.setPhone("+91-987654321" + (userId % 10));
        s.setSkills(skills);
        s.setCertifications(certs);
        s.setPlacementStatus(status);
        s.setPlacedCompany(company);
        s.setPlacedPackageLpa(pkg);
        s.setLinkedinUrl("https://linkedin.com/in/" + roll.toLowerCase());
        s.setGithubUrl("https://github.com/" + roll.toLowerCase());

        double[] sgpas = {s1, s2, s3};
        for (int i = 0; i < sgpas.length; i++) {
            AcademicRecord r = new AcademicRecord();
            r.setStudent(s);
            r.setSemester(i + 1);
            r.setSgpa(sgpas[i]);
            r.setCredits(22);
            r.setBacklogs(i == 2 && backlogs > 0 ? backlogs : 0);
            r.setAcademicYear("202" + (4 + i / 2) + "-202" + (5 + i / 2));
            s.getAcademicRecords().add(r);
        }
        repo.save(s);
    }
}
