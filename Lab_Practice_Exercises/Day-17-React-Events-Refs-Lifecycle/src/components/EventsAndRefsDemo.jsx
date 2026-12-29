import { useRef, useState } from "react";

export function EventsAndRefsDemo() {
  const [text, setText] = useState("");
  const inputRef = useRef(null);
  const boxRef = useRef(null);

  const handleSubmit = (e) => {
    e.preventDefault();
    alert(`Submitted: ${text}`);
    setText("");
  };

  return (
    <div ref={boxRef} style={{ border: "1px dashed #64748b", padding: 16 }}>
      <form onSubmit={handleSubmit}>
        <input ref={inputRef} value={text} onChange={(e) => setText(e.target.value)} placeholder="Type note..." />
        <button type="submit">Submit</button>
      </form>
      <button type="button" onClick={() => inputRef.current?.focus()}>Focus Input</button>
      <button type="button" onClick={() => alert(`Val: ${inputRef.current?.value}, Width: ${boxRef.current?.offsetWidth}px`)}>
        Read DOM Info
      </button>
    </div>
  );
}
