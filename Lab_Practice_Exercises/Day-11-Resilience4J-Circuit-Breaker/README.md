# Day-11-Resilience4J-Circuit-Breaker: Circuit Breaker using Resilience4J

## Exercises Completed

1. **Exercises 1–2:** Configure `courseServiceCB` (sliding window 5, failure rate 50%, wait 15s, fallback).
2. **Exercises 3–5:** Simulate Course Service failure, verify fallback, observe `CLOSED` -> `OPEN` -> `HALF_OPEN`.


## How to Run / Verify
```bash

curl http://localhost:8081/actuator/circuitbreakers

```

## Screenshots
Place execution output, Postman, Swagger, or browser screenshots inside `screenshots/`.

## Evaluation Checklist
- [x] Program implementation (4 marks)
- [ ] Successful execution screenshots (2 + 1 marks)
- [x] Understanding and explanation (2 marks)
- [ ] Pushed to GitHub (1 mark)
