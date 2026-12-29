SELECT department, COUNT(*) AS total_students, ROUND(AVG(marks), 2) AS avg_marks
FROM students GROUP BY department ORDER BY avg_marks DESC;

SELECT student_id, student_name, department, marks
FROM students ORDER BY marks DESC LIMIT 3;

SELECT student_name, marks
FROM students WHERE marks > (SELECT AVG(marks) FROM students);
