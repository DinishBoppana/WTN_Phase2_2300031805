import { useEffect, useState } from "react";
import { getAllStudents, createStudent, updateStudent, deleteStudent } from "../services/studentApi";

const EMPTY = { studentName: "", department: "CSE", email: "", marks: "" };

export function StudentManager() {
  const [students, setStudents] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const loadStudents = async () => {
    setLoading(true); setError("");
    try {
      const { data } = await getAllStudents();
      setStudents(data);
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load students.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadStudents(); }, []);

  const handleSubmit = async (e) => {
    e.preventDefault(); setError("");
    try {
      const payload = { ...form, marks: Number(form.marks) };
      if (editingId) await updateStudent(editingId, payload);
      else await createStudent(payload);
      setForm(EMPTY); setEditingId(null);
      await loadStudents();
    } catch (err) {
      setError(err.response?.data?.message || "Save failed.");
    }
  };

  const handleDelete = async (id) => {
    try { await deleteStudent(id); await loadStudents(); }
    catch { setError("Delete failed."); }
  };

  const visible = students.filter((s) =>
    s.studentName.toLowerCase().includes(search.toLowerCase()) ||
    s.department.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div style={{ padding: 20 }}>
      <h2>Student Management (React + Spring Boot)</h2>
      {error && <div style={{ background: "#fee2e2", color: "#991b1b", padding: 10 }}>{error}</div>}
      {loading && <p>Loading...</p>}
      <form onSubmit={handleSubmit}>
        <input placeholder="Name" value={form.studentName} onChange={(e) => setForm({ ...form, studentName: e.target.value })} required />
        <input placeholder="Dept" value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} required />
        <input type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
        <input type="number" placeholder="Marks" min="0" max="100" value={form.marks} onChange={(e) => setForm({ ...form, marks: e.target.value })} required />
        <button type="submit">{editingId ? "Update" : "Register"}</button>
      </form>
      <input placeholder="Search..." value={search} onChange={(e) => setSearch(e.target.value)} />
      <table border="1" cellPadding="8" style={{ width: "100%", marginTop: 12 }}>
        <thead><tr><th>ID</th><th>Name</th><th>Dept</th><th>Email</th><th>Marks</th><th>Actions</th></tr></thead>
        <tbody>
          {visible.map((s) => (
            <tr key={s.studentID}>
              <td>{s.studentID}</td><td>{s.studentName}</td><td>{s.department}</td><td>{s.email}</td><td>{s.marks}</td>
              <td>
                <button onClick={() => { setEditingId(s.studentID); setForm(s); }}>Edit</button>
                <button onClick={() => handleDelete(s.studentID)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
