import { useRef } from "react";

export function UncontrolledStudentForm() {
  const nameRef = useRef(null);
  const rollRef = useRef(null);
  const handleSubmit = (e) => {
    e.preventDefault();
    alert(`Name: ${nameRef.current.value}, Roll: ${rollRef.current.value}`);
  };
  return (
    <form onSubmit={handleSubmit}>
      <input ref={nameRef} placeholder="Student Name" />
      <input ref={rollRef} placeholder="Roll Number" />
      <button type="submit">Submit</button>
    </form>
  );
}
