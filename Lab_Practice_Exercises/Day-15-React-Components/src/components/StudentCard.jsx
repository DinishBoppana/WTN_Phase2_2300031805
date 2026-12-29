export function StudentCard({ student, onSelect }) {
  return (
    <div onClick={() => onSelect?.(student)}
         style={{ border: "1px solid #cbd5e1", borderRadius: 8, padding: "1rem", cursor: "pointer" }}>
      <h3>{student.studentName}</h3>
      <p>ID: {student.studentID} | Dept: {student.department}</p>
      <p>Marks: <strong>{student.marks}</strong></p>
    </div>
  );
}
