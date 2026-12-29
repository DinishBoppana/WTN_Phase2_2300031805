import { useState } from "react";

export function DataFetcher({ items, render }) {
  const [filter, setFilter] = useState("");
  const visible = items.filter((item) => item.toLowerCase().includes(filter.toLowerCase()));
  return (
    <div>
      <input placeholder="Filter..." value={filter} onChange={(e) => setFilter(e.target.value)} />
      {render(visible)}
    </div>
  );
}
