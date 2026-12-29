import { useState } from "react";

export function StudentSearch({ students }) {
  const [query, setQuery] = useState("");
  const filtered = students.filter(
    (s) =>
      s.studentName.toLowerCase().includes(query.toLowerCase()) ||
      s.department.toLowerCase().includes(query.toLowerCase())
  );

  return (
    <div>
      <input type="search" placeholder="Search by name or department..."
             value={query} onChange={(e) => setQuery(e.target.value)} />
      <ul>
        {filtered.map((s) => (
          <li key={s.studentID}>{s.studentName} – {s.department} ({s.marks})</li>
        ))}
      </ul>
    </div>
  );
}
