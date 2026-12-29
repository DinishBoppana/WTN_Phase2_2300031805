const http = require("http");

const students = [
  { studentID: 1, studentName: "Aarav Sharma", department: "CSE", marks: 88.5 },
  { studentID: 2, studentName: "Priya Nair", department: "ECE", marks: 92.0 },
];

const server = http.createServer((req, res) => {
  res.setHeader("Access-Control-Allow-Origin", "*");
  if (req.url === "/students" && req.method === "GET") {
    res.writeHead(200, { "Content-Type": "application/json" });
    res.end(JSON.stringify(students));
  } else {
    res.writeHead(404, { "Content-Type": "application/json" });
    res.end(JSON.stringify({ error: "Route not found" }));
  }
});

server.listen(3001, () => console.log("JSON API at http://localhost:3001/students"));
