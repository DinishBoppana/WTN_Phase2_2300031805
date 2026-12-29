# Day-03-JPA-Advanced: Spring Data JPA Advanced Operations

## Exercises Completed

1. **Exercise 1:** Pagination and sorting (`page`, `size`, sort by name, sort by marks, department filter).
2. **Exercise 2:** Entity relationships: `Student`-`Address` (`@OneToOne`), `Department`-`Student` (`@OneToMany`/`@ManyToOne`), `Student`-`Course` (`@ManyToMany`).
3. **Exercise 3:** Custom JPQL queries in `StudentRepository`.


## How to Run / Verify
```bash

mvn spring-boot:run
curl "http://localhost:8080/students/page?page=0&size=5&sortBy=studentName&direction=asc"
curl "http://localhost:8080/students/sorted/marks"
curl "http://localhost:8080/students/marks-range?min=75&max=95"

```

## Screenshots
Place execution output, Postman, Swagger, or browser screenshots inside `screenshots/`.

## Evaluation Checklist
- [x] Program implementation (4 marks)
- [ ] Successful execution screenshots (2 + 1 marks)
- [x] Understanding and explanation (2 marks)
- [ ] Pushed to GitHub (1 mark)
