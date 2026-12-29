import { Component } from '@angular/core';
import { StudentCardComponent } from './student-card.component';

@Component({
  selector: 'app-parent',
  standalone: true,
  imports: [StudentCardComponent],
  template: `
    <div style="display:flex;gap:12px;">
      @for (s of students; track s.studentID) {
        <app-student-card [student]="s" (studentSelected)="selected = $event" />
      }
    </div>
    @if (selected) { <p>Selected: {{ selected.studentName }}</p> }
  `,
})
export class ParentComponent {
  students = [
    { studentID: 1, studentName: 'Aarav Sharma', department: 'CSE', marks: 88 },
    { studentID: 2, studentName: 'Priya Nair', department: 'ECE', marks: 92 },
  ];
  selected: any = null;
}
