package com.upms.user.config;

import com.upms.common.enums.Role;
import com.upms.user.entity.AcademicConfig;
import com.upms.user.entity.Department;
import com.upms.user.entity.UserRecord;
import com.upms.user.repository.AcademicConfigRepository;
import com.upms.user.repository.DepartmentRepository;
import com.upms.user.repository.UserRecordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class UserDataInitializer implements CommandLineRunner {
    private final UserRecordRepository userRepo;
    private final DepartmentRepository deptRepo;
    private final AcademicConfigRepository configRepo;
    private final boolean seedEnabled;

    public UserDataInitializer(UserRecordRepository userRepo, DepartmentRepository deptRepo,
                               AcademicConfigRepository configRepo,
                               @Value("${upms.seed.enabled:true}") boolean seedEnabled) {
        this.userRepo = userRepo;
        this.deptRepo = deptRepo;
        this.configRepo = configRepo;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled) return;
        seedDept("CSE", "Computer Science & Engineering", "Dr. Kavita Rao");
        seedDept("IT", "Information Technology", "Dr. Sanjay Gupta");
        seedDept("ECE", "Electronics & Communication Engineering", "Dr. Rajesh Iyer");
        seedDept("EEE", "Electrical & Electronics Engineering", "Dr. Anita Desai");
        seedDept("MECH", "Mechanical Engineering", "Dr. Vikram Joshi");
        seedDept("CIVIL", "Civil Engineering", "Dr. Suresh Kumar");
        seedDept("AIDS", "Artificial Intelligence & Data Science", "Dr. Neha Kulkarni");

        if (configRepo.findByAcademicYear("2026-2027").isEmpty()) {
            AcademicConfig ac = new AcademicConfig();
            ac.setAcademicYear("2026-2027");
            ac.setDefaultMinCgpa(6.5);
            ac.setDefaultMaxBacklogs(0);
            ac.setMaxApplicationsPerStudent(15);
            ac.setAllowWithdrawalBeforeTest(true);
            ac.setActiveCycle(true);
            configRepo.save(ac);
        }

        seedUser(1L, "admin@upms.edu", "Dr. System Administrator", Role.ADMIN, "ADMIN", "+91-9800000001", "Director of Systems");
        seedUser(2L, "officer@upms.edu", "Prof. Meera Nair", Role.PLACEMENT_OFFICER, "CSE", "+91-9800000002", "Chief Placement Officer");
        seedUser(3L, "recruiter@techcorp.com", "Rohan Kulkarni", Role.RECRUITER, "EXTERNAL", "+91-9800000003", "Lead Talent Acquisition");
        seedUser(4L, "recruiter@cloudscale.io", "Ananya Verma", Role.RECRUITER, "EXTERNAL", "+91-9800000004", "University Recruiting Manager");
        seedUser(5L, "aarav.sharma@upms.edu", "Aarav Sharma", Role.STUDENT, "CSE", "+91-9876543210", "B.Tech Final Year");
        seedUser(6L, "priya.patel@upms.edu", "Priya Patel", Role.STUDENT, "IT", "+91-9876543211", "B.Tech Final Year");
        seedUser(7L, "karthik.reddy@upms.edu", "Karthik Reddy", Role.STUDENT, "ECE", "+91-9876543212", "B.Tech Final Year");
        seedUser(8L, "diya.menon@upms.edu", "Diya Menon", Role.STUDENT, "AIDS", "+91-9876543213", "B.Tech Final Year");
    }

    private void seedDept(String code, String name, String hod) {
        if (deptRepo.existsByCodeIgnoreCase(code)) return;
        Department d = new Department();
        d.setCode(code);
        d.setName(name);
        d.setHeadOfDepartment(hod);
        d.setActive(true);
        deptRepo.save(d);
    }

    private void seedUser(Long authId, String email, String name, Role role, String dept, String phone, String designation) {
        if (userRepo.findByEmailIgnoreCase(email).isPresent()) return;
        UserRecord u = new UserRecord();
        u.setAuthUserId(authId);
        u.setEmail(email);
        u.setFullName(name);
        u.setRole(role);
        u.setDepartment(dept);
        u.setPhone(phone);
        u.setDesignation(designation);
        u.setActive(true);
        userRepo.save(u);
    }
}
