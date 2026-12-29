function Welcome() {
  const student = {
    id: 101,
    name: "Aarav Sharma",
    department: "CSE",
    email: "aarav@wipro.edu",
    marks: 88.5,
  };

  return (
    <section className="welcome-card">
      <h2>Welcome, {student.name}!</h2>
      <p><strong>Student ID:</strong> {student.id}</p>
      <p><strong>Department:</strong> {student.department}</p>
      <p><strong>Email:</strong> {student.email}</p>
      <p><strong>Marks:</strong> {student.marks}%</p>
    </section>
  );
}

export default Welcome;
