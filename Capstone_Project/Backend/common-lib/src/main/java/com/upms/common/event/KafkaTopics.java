package com.upms.common.event;

public final class KafkaTopics {
    private KafkaTopics() {}

    public static final String USER_REGISTERED = "user-registered";
    public static final String STUDENT_PROFILE_UPDATED = "student-profile-updated";
    public static final String COMPANY_APPROVED = "company-approved";
    public static final String PLACEMENT_DRIVE_PUBLISHED = "placement-drive-published";
    public static final String ELIGIBILITY_EVALUATED = "eligibility-evaluated";
    public static final String APPLICATION_SUBMITTED = "application-submitted";
    public static final String APPLICATION_STATUS_UPDATED = "application-status-updated";
    public static final String INTERVIEW_SCHEDULED = "interview-scheduled";
    public static final String STUDENT_SELECTED = "student-selected";
    public static final String STUDENT_REJECTED = "student-rejected";
    public static final String NOTIFICATION_REQUESTED = "notification-requested";
}
