import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-student-directory',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <select [(ngModel)]="selectedDept">
      <option value="ALL">All</option><option value="CSE">CSE</option><option value="ECE">ECE</option><option value="IT">IT</option>
    </select>
    @if (filteredStudents.length === 0) {
      <p>No students found.</p>
    } @else {
      <table border="1" cellpadding="6">
        @for (s of filteredStudents; track s.id) {
          <tr [ngClass]="{ 'high-scorer': s.marks >= 90 }" [ngStyle]="{ color: s.marks < 40 ? 'red' : 'inherit' }">
            <td>{{ s.name | uppercase }}</td>
            <td>{{ s.dept | lowercase }}</td>
            <td>{{ s.marks | number:'1.1-2' }}</td>
            <td>{{ s.fee | currency:'INR' }}</td>
            <td>{{ s.joinedOn | date:'mediumDate' }}</td>
            <td>
              @switch (true) {
                @case (s.marks >= 75) { Distinction }
                @case (s.marks >= 40) { Pass }
                @default { Fail }
              }
            </td>
          </tr>
        }
      </table>
    }
  `,
})
export class StudentDirectoryComponent {
  selectedDept = 'ALL';
  students = [
    { id: 1, name: 'Aarav Sharma', dept: 'CSE', marks: 91.5, fee: 45000, joinedOn: new Date(2025, 6, 15) },
    { id: 2, name: 'Priya Nair', dept: 'ECE', marks: 84.0, fee: 42000, joinedOn: new Date(2025, 6, 20) },
    { id: 3, name: 'Rohan Verma', dept: 'IT', marks: 36.25, fee: 40000, joinedOn: new Date(2025, 7, 1) },
  ];
  get filteredStudents() {
    return this.selectedDept === 'ALL' ? this.students : this.students.filter((s) => s.dept === this.selectedDept);
  }
}
