const http = require("http");

const server = http.createServer((req, res) => {
  res.writeHead(200, { "Content-Type": "text/plain" });
  res.end("Hello from Wipro TalentNext Node.js HTTP Server!\n");
});

server.listen(3000, () => console.log("Running at http://localhost:3000"));
