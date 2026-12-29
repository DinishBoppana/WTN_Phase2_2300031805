# Day-01-Spring-REST: Spring REST API Fundamentals

## Exercises Completed

1. **Exercise 1:** Spring Boot Student Management application with `Student` (`studentID`, `studentName`, `department`, `email`, `marks`) and `StudentController` implementing `GET /students`, `GET /students/{id}`, `POST /students`, `PUT /students/{id}`, `DELETE /students/{id}`.
2. **Exercise 2:** Postman & cURL test commands for all CRUD endpoints.


## How to Run / Verify
```bash

mvn spring-boot:run
curl -s http://localhost:8080/students
curl -s http://localhost:8080/students/1
curl -s -X POST http://localhost:8080/students -H "Content-Type: application/json" \
  -d '{"studentName":"Kiran Rao","department":"IT","email":"kiran@wipro.edu","marks":84.0}'
curl -s -X PUT http://localhost:8080/students/1 -H "Content-Type: application/json" \
  -d '{"studentName":"Aarav Sharma","department":"CSE","email":"aarav.s@wipro.edu","marks":91.5}'
curl -i -X DELETE http://localhost:8080/students/2

```

## Screenshots
Place execution output, Postman, Swagger, or browser screenshots inside `screenshots/`.

## Evaluation Checklist
- [x] Program implementation (4 marks)
- [ ] Successful execution screenshots (2 + 1 marks)
- [x] Understanding and explanation (2 marks)
- [ ] Pushed to GitHub (1 mark)
