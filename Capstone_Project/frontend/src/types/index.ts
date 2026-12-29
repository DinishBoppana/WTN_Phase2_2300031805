export type Role = 'ADMIN' | 'STUDENT' | 'PLACEMENT_OFFICER' | 'RECRUITER';

export type ApplicationStatus =
  | 'APPLIED'
  | 'UNDER_REVIEW'
  | 'APTITUDE_TEST'
  | 'TECHNICAL_TEST'
  | 'INTERVIEW_SCHEDULED'
  | 'SELECTED'
  | 'REJECTED'
  | 'WITHDRAWN';

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  errors?: string[];
  correlationId?: string;
  timestamp: string;
}

export interface PageResponse<T> {
  items: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface AuthUser {
  id: number;
  email: string;
  fullName: string;
  role: Role;
  active: boolean;
  lastLoginAt?: string;
  createdAt?: string;
}

export interface AuthTokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInMs: number;
  user: AuthUser;
}

export interface AcademicRecord {
  id?: number;
  semester: number;
  sgpa: number;
  credits: number;
  backlogs: number;
  academicYear?: string;
}

export interface Student {
  id: number;
  userId?: number;
  email: string;
  fullName: string;
  rollNumber?: string;
  phone?: string;
  gender?: string;
  dateOfBirth?: string;
  address?: string;
  department: string;
  branch?: string;
  graduationYear: number;
  cgpa: number;
  tenthPercent: number;
  twelfthPercent: number;
  activeBacklogs: number;
  historyOfBacklogs: number;
  skills: string;
  certifications: string;
  linkedinUrl?: string;
  githubUrl?: string;
  portfolioUrl?: string;
  placementStatus: string;
  placedCompany?: string;
  placedPackageLpa?: number;
  resumeFileName?: string;
  resumeSizeBytes?: number;
  resumeUploadedAt?: string;
  academicRecords: AcademicRecord[];
}

export interface Company {
  id: number;
  name: string;
  industry: string;
  location: string;
  website?: string;
  description?: string;
  recruiterName?: string;
  recruiterEmail: string;
  recruiterPhone?: string;
  companySize?: string;
  approvalStatus: string;
  approvalRemarks?: string;
  approvedBy?: string;
  totalHires: number;
  drivesConducted: number;
  createdAt: string;
}

export interface EligibilityResult {
  driveId: number;
  studentId: number;
  studentEmail: string;
  eligible: boolean;
  reasons: string[];
  passedChecks: string[];
}

export interface EligibilityCriteria {
  id?: number;
  driveId: number;
  driveTitle?: string;
  minCgpa: number;
  allowedDepartments: string;
  graduationYear?: number;
  maxBacklogs: number;
  minTenthPercent: number;
  minTwelfthPercent: number;
  requiredSkills?: string;
  additionalNotes?: string;
  allowAlreadyPlaced: boolean;
}

export interface PlacementDrive {
  id: number;
  companyId: number;
  companyName: string;
  title: string;
  jobRole: string;
  jobDescription?: string;
  packageLpa: number;
  location?: string;
  employmentType: string;
  applicationDeadline?: string;
  driveDate?: string;
  recruitmentRounds?: string;
  status: string;
  registrationFee: number;
  vacancies: number;
  recruiterEmail?: string;
  eligibility?: EligibilityResult;
  alreadyApplied?: boolean;
}

export interface ApplicationStatusHistory {
  id: number;
  fromStatus?: ApplicationStatus;
  toStatus: ApplicationStatus;
  changedBy: string;
  notes?: string;
  changedAt: string;
}

export interface PlacementApplication {
  id: number;
  driveId: number;
  driveTitle: string;
  companyId: number;
  companyName: string;
  packageLpa?: number;
  studentId: number;
  studentEmail: string;
  studentName: string;
  department?: string;
  studentCgpa?: number;
  resumeFileName?: string;
  status: ApplicationStatus;
  coverNote?: string;
  remarks?: string;
  history: ApplicationStatusHistory[];
  appliedAt: string;
  updatedAt: string;
}

export interface TestResult {
  id: number;
  driveId: number;
  driveTitle: string;
  studentId: number;
  studentEmail: string;
  studentName: string;
  testType: string;
  score: number;
  maxScore: number;
  resultStatus: string;
  remarks?: string;
  evaluatedBy?: string;
  evaluatedAt: string;
}

export interface InterviewSchedule {
  id: number;
  driveId: number;
  companyName: string;
  driveTitle: string;
  studentId: number;
  studentEmail: string;
  studentName: string;
  roundName: string;
  scheduledAt: string;
  mode: string;
  locationOrLink?: string;
  interviewerName?: string;
  status: string;
  outcome: string;
  feedback?: string;
}

export interface InterviewSlot {
  id: number;
  driveId: number;
  driveTitle: string;
  companyName: string;
  slotTime: string;
  capacity: number;
  bookedCount: number;
  venueOrLink?: string;
  active: boolean;
}

export interface SlotBooking {
  id: number;
  slotId: number;
  driveId: number;
  driveTitle: string;
  companyName: string;
  studentEmail: string;
  studentName: string;
  status: string;
  bookingRef: string;
  bookedAt: string;
}

export interface AppNotification {
  id: number;
  recipientEmail: string;
  title: string;
  message: string;
  category: string;
  channel: string;
  deliveryStatus: string;
  readFlag: boolean;
  createdAt: string;
}

export interface Department {
  id: number;
  code: string;
  name: string;
  headOfDepartment?: string;
  active: boolean;
}

export interface PaymentRecord {
  id: number;
  transactionRef: string;
  driveId?: number;
  purpose: string;
  payerEmail: string;
  payerName: string;
  amount: number;
  currency: string;
  status: string;
  mode: string;
  createdAt: string;
}

export interface AuditLog {
  id: number;
  actorEmail: string;
  actorRole: string;
  serviceName: string;
  action: string;
  description: string;
  createdAt: string;
}
