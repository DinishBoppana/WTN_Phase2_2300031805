package com.upms.eligibility.service;

import com.upms.eligibility.entity.EligibilityCriteria;
import com.upms.eligibility.service.EligibilityEvaluator.EvaluationResult;
import com.upms.eligibility.service.EligibilityEvaluator.StudentSnapshot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EligibilityEvaluatorTest {
    private final EligibilityEvaluator evaluator = new EligibilityEvaluator();

    private EligibilityCriteria sampleCriteria() {
        EligibilityCriteria c = new EligibilityCriteria();
        c.setDriveId(1L);
        c.setMinCgpa(7.0);
        c.setAllowedDepartments("CSE,IT,AIDS");
        c.setGraduationYear(2027);
        c.setMaxBacklogs(0);
        c.setMinTenthPercent(70.0);
        c.setMinTwelfthPercent(70.0);
        c.setAllowAlreadyPlaced(false);
        return c;
    }

    @Test
    void eligibleStudentPassesAllChecks() {
        StudentSnapshot s = new StudentSnapshot(
                1L, "aarav@upms.edu", "Aarav Sharma", "CSE", 2027, 8.9, 0, 92.0, 91.0, "Java,Spring", "UNPLACED");
        EvaluationResult res = evaluator.evaluate(sampleCriteria(), s);

        assertTrue(res.eligible());
        assertTrue(res.reasons().isEmpty());
        assertFalse(res.passedChecks().isEmpty());
    }

    @Test
    void lowCgpaAndBacklogAndDepartmentFailWithClearReasons() {
        StudentSnapshot s = new StudentSnapshot(
                2L, "karthik@upms.edu", "Karthik Reddy", "ECE", 2027, 6.4, 1, 80.0, 82.0, "C++", "UNPLACED");
        EvaluationResult res = evaluator.evaluate(sampleCriteria(), s);

        assertFalse(res.eligible());
        assertEquals(3, res.reasons().size());
        assertTrue(res.reasons().stream().anyMatch(r -> r.contains("CGPA")));
        assertTrue(res.reasons().stream().anyMatch(r -> r.contains("Department")));
        assertTrue(res.reasons().stream().anyMatch(r -> r.contains("backlog")));
    }

    @Test
    void alreadyPlacedStudentBlockedWhenPolicyDisallows() {
        StudentSnapshot s = new StudentSnapshot(
                3L, "diya@upms.edu", "Diya Menon", "AIDS", 2027, 9.2, 0, 95.0, 94.0, "Python", "PLACED");
        EvaluationResult res = evaluator.evaluate(sampleCriteria(), s);

        assertFalse(res.eligible());
        assertTrue(res.reasons().stream().anyMatch(r -> r.toLowerCase().contains("already placed")));

        EligibilityCriteria allowPlaced = sampleCriteria();
        allowPlaced.setAllowAlreadyPlaced(true);
        assertTrue(evaluator.evaluate(allowPlaced, s).eligible());
    }
}
