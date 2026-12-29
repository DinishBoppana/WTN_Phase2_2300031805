import { useState } from "react";
import { StudentCard } from "./StudentCard";
import { StudentDetails } from "./StudentDetails";

const INITIAL_STUDENTS = [
  { studentID: 1, studentName: "Aarav Sharma", department: "CSE", email: "aarav@wipro.edu", marks: 88 },
  { studentID: 2, studentName: "Priya Nair", department: "ECE", email: "priya@wipro.edu", marks: 92 },
  { studentID: 3, studentName: "Kiran Rao", department: "IT", email: "kiran@wipro.edu", marks: 79 },
  { studentID: 4, studentName: "Sneha Patel", department: "CSE", email: "sneha@wipro.edu", marks: 95 },
  { studentID: 5, studentName: "Rohan Verma", department: "MECH", email: "rohan@wipro.edu", marks: 68 },
];

export function StudentList() {
  const [selected, setSelected] = useState(null);
  return (
    <main style={{ padding: "1.5rem" }}>
      <h2>Students ({INITIAL_STUDENTS.length})</h2>
      <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fill, minmax(220px, 1fr))", gap: "1rem" }}>
        {INITIAL_STUDENTS.map((s) => (
          <StudentCard key={s.studentID} student={s} onSelect={setSelected} />
        ))}
      </div>
      <StudentDetails student={selected} />
    </main>
  );
}
