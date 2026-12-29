# Day-08-Convert-Monolith-to-Microservices: Convert Monolith into Microservices

## Exercises Completed

1. **Student Service** on port `8081` (`student_svc_db`)
2. **Course Service** on port `8082` (`course_svc_db`)
3. **Marks Service** on port `8083` (`marks_svc_db`)


## How to Run / Verify
```bash

mysql -u root -p < database/init.sql
# Start each service in its own terminal and test via Postman

```

## Screenshots
Place execution output, Postman, Swagger, or browser screenshots inside `screenshots/`.

## Evaluation Checklist
- [x] Program implementation (4 marks)
- [ ] Successful execution screenshots (2 + 1 marks)
- [x] Understanding and explanation (2 marks)
- [ ] Pushed to GitHub (1 mark)
