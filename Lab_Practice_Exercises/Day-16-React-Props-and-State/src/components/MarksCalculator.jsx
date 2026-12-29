import { useState } from "react";

export function MarksCalculator() {
  const [marks, setMarks] = useState({ java: "", react: "", sql: "" });
  const values = [Number(marks.java) || 0, Number(marks.react) || 0, Number(marks.sql) || 0];
  const total = values.reduce((a, b) => a + b, 0);
  const average = (total / 3).toFixed(2);
  const isPass = values.every((m) => m >= 40);

  return (
    <div>
      <h3>Marks Calculator</h3>
      {["java", "react", "sql"].map((subj) => (
        <div key={subj}>
          <label>{subj.toUpperCase()}: </label>
          <input type="number" min="0" max="100" value={marks[subj]}
                 onChange={(e) => setMarks({ ...marks, [subj]: e.target.value })} />
        </div>
      ))}
      <p><strong>Total:</strong> {total} / 300</p>
      <p><strong>Average:</strong> {average}%</p>
      <p><strong>Result:</strong> {isPass ? "PASS" : "FAIL"}</p>
    </div>
  );
}
