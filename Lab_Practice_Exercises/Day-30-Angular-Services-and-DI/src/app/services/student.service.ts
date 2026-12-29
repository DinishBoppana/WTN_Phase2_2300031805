import { Injectable } from '@angular/core';
import { Student } from '../models/student.model';

@Injectable({ providedIn: 'root' })
export class StudentService {
  private students: Student[] = [
    { studentID: 1, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@wipro.edu', marks: 88 },
    { studentID: 2, studentName: 'Priya Nair', department: 'ECE', email: 'priya@wipro.edu', marks: 92 },
  ];

  getStudents(): Student[] { return [...this.students]; }
  getStudentById(id: number): Student | undefined { return this.students.find((s) => s.studentID === id); }
  addStudent(s: Student): Student {
    const nextId = this.students.length ? Math.max(...this.students.map((x) => x.studentID || 0)) + 1 : 1;
    const created = { ...s, studentID: nextId };
    this.students.push(created);
    return created;
  }
  updateStudent(id: number, updated: Student): boolean {
    const idx = this.students.findIndex((s) => s.studentID === id);
    if (idx === -1) return false;
    this.students[idx] = { ...updated, studentID: id };
    return true;
  }
  deleteStudent(id: number): void { this.students = this.students.filter((s) => s.studentID !== id); }
}
