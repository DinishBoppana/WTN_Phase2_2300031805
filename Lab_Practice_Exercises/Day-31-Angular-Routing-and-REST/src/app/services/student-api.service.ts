import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Student } from '../models/student.model';

@Injectable({ providedIn: 'root' })
export class StudentApiService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/students';

  getAll(): Observable<Student[]> { return this.http.get<Student[]>(this.apiUrl); }
  getById(id: number): Observable<Student> { return this.http.get<Student>(`${this.apiUrl}/${id}`); }
  create(s: Student): Observable<Student> { return this.http.post<Student>(this.apiUrl, s); }
  update(id: number, s: Student): Observable<Student> { return this.http.put<Student>(`${this.apiUrl}/${id}`, s); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.apiUrl}/${id}`); }
}
