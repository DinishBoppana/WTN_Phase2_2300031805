export function StudentDetails({ student }) {
  if (!student) return <p>Select a student card to view details.</p>;
  return (
    <div style={{ border: "2px solid #1e3a8a", borderRadius: 8, padding: "1rem", marginTop: "1rem" }}>
      <h3>Selected Student Details</h3>
      <p><strong>Name:</strong> {student.studentName}</p>
      <p><strong>Email:</strong> {student.email}</p>
      <p><strong>Department:</strong> {student.department}</p>
      <p><strong>Marks:</strong> {student.marks}</p>
    </div>
  );
}
