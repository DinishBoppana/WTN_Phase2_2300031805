import { Component, Input, Output, EventEmitter } from '@angular/core';

@Component({
  selector: 'app-student-card',
  standalone: true,
  template: `<div (click)="studentSelected.emit(student)" style="border:1px solid #cbd5e1;padding:12px;cursor:pointer;">
    <h4>{{ student.studentName }}</h4><p>{{ student.department }} | {{ student.marks }}</p>
  </div>`,
})
export class StudentCardComponent {
  @Input({ required: true }) student!: { studentID: number; studentName: string; department: string; marks: number };
  @Output() studentSelected = new EventEmitter<any>();
}
