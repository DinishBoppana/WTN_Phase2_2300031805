# Day-04-Exception-Handling: Exception Handling and REST API Validation

## Exercises Completed

1. **Exercise 1:** Custom exceptions (`StudentNotFoundException`, `DuplicateStudentException`, `InvalidMarksException`).
2. **Exercise 2:** Global exception handler using `@ControllerAdvice` and `@ExceptionHandler`.
3. **Exercise 3:** Bean Validation (`@Valid`, `@NotBlank`, `@Email`, `@DecimalMin`, `@DecimalMax`).


## How to Run / Verify
```bash

mvn spring-boot:run
# Test validation failure (expects 400 Bad Request):
curl -i -X POST http://localhost:8080/students -H "Content-Type: application/json" \
  -d '{"studentName":"","department":"CSE","email":"bad-email","marks":150}'

```

## Screenshots
Place execution output, Postman, Swagger, or browser screenshots inside `screenshots/`.

## Evaluation Checklist
- [x] Program implementation (4 marks)
- [ ] Successful execution screenshots (2 + 1 marks)
- [x] Understanding and explanation (2 marks)
- [ ] Pushed to GitHub (1 mark)
