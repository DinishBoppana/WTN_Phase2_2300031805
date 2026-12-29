# GenAI REST API Test Cases

| TC ID | Endpoint | Input | Expected Status |
|-------|----------|-------|-----------------|
| TC-01 | `POST /api/students` | Valid student (`marks: 88.5`) | `201 Created` |
| TC-02 | `POST /api/students` | Empty `studentName` | `400 Bad Request` |
| TC-03 | `POST /api/students` | Invalid email | `400 Bad Request` |
| TC-04 | `POST /api/students` | `marks: 105` | `400 Bad Request` |
| TC-05 | `POST /api/students` | Duplicate email | `409 Conflict` |
| TC-06 | `GET /api/students/9999` | Missing ID | `404 Not Found` |
| TC-07 | `PUT /api/students/1` | Updated `marks: 95` | `200 OK` |
| TC-08 | `DELETE /api/students/1` | Existing ID | `204 No Content` |
