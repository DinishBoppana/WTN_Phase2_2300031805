import { useEffect, useState } from "react";

export function StudentLifecycleHook() {
  const [count, setCount] = useState(0);

  useEffect(() => {
    console.log("Mounted (useEffect)");
    return () => console.log("Unmounted (cleanup)");
  }, []);

  useEffect(() => {
    if (count > 0) console.log("Updated count:", count);
  }, [count]);

  return <button onClick={() => setCount((c) => c + 1)}>Hook Count: {count}</button>;
}
