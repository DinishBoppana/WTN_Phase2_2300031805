export function StudentPropsCard({ studentID, studentName, department, marks }) {
  return (
    <div style={{ border: "1px solid #94a3b8", padding: 12, borderRadius: 6 }}>
      <h3>{studentName}</h3>
      <p>ID: {studentID} | Dept: {department}</p>
      <p>Marks: {marks} ({marks >= 40 ? "Pass" : "Fail"})</p>
    </div>
  );
}
