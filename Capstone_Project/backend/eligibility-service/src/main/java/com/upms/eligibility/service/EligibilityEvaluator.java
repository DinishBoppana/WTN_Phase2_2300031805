package com.upms.eligibility.service;

import com.upms.eligibility.entity.EligibilityCriteria;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EligibilityEvaluator {

    public record StudentSnapshot(
            Long studentId, String email, String fullName, String department,
            Integer graduationYear, Double cgpa, Integer activeBacklogs,
            Double tenthPercent, Double twelfthPercent, String skills, String placementStatus
    ) {}

    public record EvaluationResult(
            Long driveId, Long studentId, String studentEmail,
            boolean eligible, List<String> reasons, List<String> passedChecks
    ) {}

    public EvaluationResult evaluate(EligibilityCriteria c, StudentSnapshot s) {
        List<String> failures = new ArrayList<>();
        List<String> passed = new ArrayList<>();

        double cgpa = s.cgpa() != null ? s.cgpa() : 0.0;
        if (cgpa < c.getMinCgpa()) {
            failures.add(String.format("CGPA %.2f is below required minimum %.2f", cgpa, c.getMinCgpa()));
        } else {
            passed.add(String.format("CGPA %.2f meets minimum %.2f", cgpa, c.getMinCgpa()));
        }

        if (c.getAllowedDepartments() != null && !c.getAllowedDepartments().isBlank()
                && !c.getAllowedDepartments().equalsIgnoreCase("ALL")) {
            Set<String> allowed = Arrays.stream(c.getAllowedDepartments().split(","))
                    .map(String::trim).map(String::toUpperCase).filter(d -> !d.isEmpty())
                    .collect(Collectors.toSet());
            String studentDept = s.department() != null ? s.department().trim().toUpperCase() : "";
            if (!allowed.contains(studentDept)) {
                failures.add("Department '" + studentDept + "' is not in allowed list: " + String.join(", ", allowed));
            } else {
                passed.add("Department '" + studentDept + "' is permitted");
            }
        }

        if (c.getGraduationYear() != null && c.getGraduationYear() > 0) {
            if (s.graduationYear() == null || !c.getGraduationYear().equals(s.graduationYear())) {
                failures.add("Graduation year " + s.graduationYear() + " does not match required batch " + c.getGraduationYear());
            } else {
                passed.add("Graduation batch " + s.graduationYear() + " matches");
            }
        }

        int backlogs = s.activeBacklogs() != null ? s.activeBacklogs() : 0;
        if (backlogs > c.getMaxBacklogs()) {
            failures.add("Active backlogs (" + backlogs + ") exceed maximum allowed (" + c.getMaxBacklogs() + ")");
        } else {
            passed.add("Active backlogs (" + backlogs + ") within limit (" + c.getMaxBacklogs() + ")");
        }

        double tenth = s.tenthPercent() != null ? s.tenthPercent() : 0.0;
        if (c.getMinTenthPercent() > 0 && tenth < c.getMinTenthPercent()) {
            failures.add(String.format("10th percentage %.1f%% is below required %.1f%%", tenth, c.getMinTenthPercent()));
        } else if (c.getMinTenthPercent() > 0) {
            passed.add(String.format("10th percentage %.1f%% meets %.1f%%", tenth, c.getMinTenthPercent()));
        }

        double twelfth = s.twelfthPercent() != null ? s.twelfthPercent() : 0.0;
        if (c.getMinTwelfthPercent() > 0 && twelfth < c.getMinTwelfthPercent()) {
            failures.add(String.format("12th percentage %.1f%% is below required %.1f%%", twelfth, c.getMinTwelfthPercent()));
        } else if (c.getMinTwelfthPercent() > 0) {
            passed.add(String.format("12th percentage %.1f%% meets %.1f%%", twelfth, c.getMinTwelfthPercent()));
        }

        if (!c.isAllowAlreadyPlaced() && "PLACED".equalsIgnoreCase(s.placementStatus())) {
            failures.add("Already placed students are not eligible for this drive policy");
        }

        return new EvaluationResult(c.getDriveId(), s.studentId(), s.email(), failures.isEmpty(), failures, passed);
    }
}
