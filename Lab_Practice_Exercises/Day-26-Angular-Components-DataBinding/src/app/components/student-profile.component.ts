import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-student-profile',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>{{ studentName }} – Profile</h2>
    <p>Department: {{ department }} | Marks: {{ marks }}%</p>
    <img [src]="avatarUrl" [alt]="studentName" width="90" height="90" />
    <button [disabled]="marks < 40">Download Pass Certificate</button>
    <div>
      <label>Name: <input [(ngModel)]="studentName" /></label>
      <label>Marks: <input type="number" [(ngModel)]="marks" min="0" max="100" /></label>
    </div>
    <button (click)="boostMarks()">Add +5 Grace Marks</button>
    <p>{{ statusMessage }}</p>
  `,
})
export class StudentProfileComponent {
  studentName = 'Aarav Sharma';
  department = 'CSE';
  marks = 82;
  avatarUrl = 'https://via.placeholder.com/90?text=AS';
  statusMessage = '';

  boostMarks(): void {
    this.marks = Math.min(100, this.marks + 5);
    this.statusMessage = `Updated marks to ${this.marks}%`;
  }
}
