import { useState } from "react";

export function StudentRegistrationForm({ onRegister }) {
  const [form, setForm] = useState({ studentName: "", rollNumber: "", email: "", department: "CSE", gender: "Female" });
  const [errors, setErrors] = useState({});
  const [submitted, setSubmitted] = useState(null);

  const validate = () => {
    const err = {};
    if (!form.studentName.trim()) err.studentName = "Student name is required.";
    if (!/^[A-Z]{2,4}\d{3,6}$/i.test(form.rollNumber)) err.rollNumber = "Roll number format: CSE101.";
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) err.email = "Valid email is required.";
    setErrors(err);
    return Object.keys(err).length === 0;
  };

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });
  const handleSubmit = (e) => {
    e.preventDefault();
    if (!validate()) return;
    setSubmitted(form);
    onRegister?.(form);
  };

  return (
    <div>
      <form onSubmit={handleSubmit} noValidate>
        <input name="studentName" value={form.studentName} onChange={handleChange} placeholder="Student Name" />
        {errors.studentName && <span style={{ color: "red" }}>{errors.studentName}</span>}
        <input name="rollNumber" value={form.rollNumber} onChange={handleChange} placeholder="Roll Number" />
        {errors.rollNumber && <span style={{ color: "red" }}>{errors.rollNumber}</span>}
        <input name="email" type="email" value={form.email} onChange={handleChange} placeholder="Email" />
        {errors.email && <span style={{ color: "red" }}>{errors.email}</span>}
        <select name="department" value={form.department} onChange={handleChange}>
          <option value="CSE">CSE</option><option value="ECE">ECE</option><option value="IT">IT</option><option value="MECH">MECH</option>
        </select>
        <label><input type="radio" name="gender" value="Female" checked={form.gender === "Female"} onChange={handleChange} /> Female</label>
        <label><input type="radio" name="gender" value="Male" checked={form.gender === "Male"} onChange={handleChange} /> Male</label>
        <button type="submit">Register</button>
      </form>
      {submitted && <pre>{JSON.stringify(submitted, null, 2)}</pre>}
    </div>
  );
}
