package com.wipro.common.event;

public class StudentRegisteredEvent {
    private Long studentId;
    private String studentName;
    private String department;
    private String email;

    public StudentRegisteredEvent() {}
    public StudentRegisteredEvent(Long studentId, String studentName, String department, String email) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.email = email;
    }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
