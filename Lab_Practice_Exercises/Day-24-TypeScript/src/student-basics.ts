let institution: string = "Wipro TalentNext";
let departments: string[] = ["CSE", "ECE", "IT", "MECH"];

function evaluateGrade(marks: number): string {
  if (marks >= 90) return "A+";
  if (marks >= 75) return "A";
  if (marks >= 60) return "B";
  if (marks >= 40) return "C";
  return "F";
}

interface IStudentRecord {
  studentId: number;
  name: string;
  department: string;
  marks: number;
  displayInfo(): void;
}

class Student implements IStudentRecord {
  constructor(
    public studentId: number,
    public name: string,
    public department: string,
    public marks: number
  ) {}

  getGrade(): string { return evaluateGrade(this.marks); }

  displayInfo(): void {
    console.log(`ID: ${this.studentId} | ${this.name} | ${this.department} | ${this.marks} (${this.getGrade()})`);
  }
}

class HonorsStudent extends Student {
  constructor(studentId: number, name: string, department: string, marks: number, public specialization: string) {
    super(studentId, name, department, marks);
  }
  override displayInfo(): void {
    super.displayInfo();
    console.log(`   -> Honors: ${this.specialization}`);
  }
}

console.log(`${institution} Departments:`, departments.join(", "));
const students: Student[] = [
  new Student(101, "Aarav Sharma", "CSE", 88),
  new Student(102, "Priya Nair", "ECE", 93),
  new HonorsStudent(103, "Sneha Patel", "CSE", 96, "AI & Cloud Computing"),
  new Student(104, "Rohan Verma", "MECH", 38),
];
students.forEach((s) => s.displayInfo());
