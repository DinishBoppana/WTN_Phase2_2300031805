# Day-02-Spring-Data-JPA: Spring Data JPA and Database Connectivity

## Exercises Completed

1. **Exercise 1:** Connect Spring Boot to MySQL `studentdb`, configure `application.properties`, create `Student` entity, `StudentRepository extends JpaRepository`, implement `save()`, `findAll()`, `findById()`, `deleteById()`.
2. **Exercise 2:** Custom repository methods `findByDepartment()`, `findByStudentName()`, `findByMarksGreaterThan()`.
3. **Exercise 3:** SQL verification script in `schema.sql`.


## How to Run / Verify
```bash

mysql -u root -p < schema.sql
mvn spring-boot:run

```

## Screenshots
Place execution output, Postman, Swagger, or browser screenshots inside `screenshots/`.

## Evaluation Checklist
- [x] Program implementation (4 marks)
- [ ] Successful execution screenshots (2 + 1 marks)
- [x] Understanding and explanation (2 marks)
- [ ] Pushed to GitHub (1 mark)
