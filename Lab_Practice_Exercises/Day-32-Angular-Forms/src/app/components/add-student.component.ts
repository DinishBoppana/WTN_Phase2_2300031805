import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-add-student',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="onSubmit()">
      <input formControlName="studentName" placeholder="Name" />
      <input formControlName="rollNumber" placeholder="Roll No (e.g., CSE101)" />
      <input type="email" formControlName="email" placeholder="Email" />
      <input formControlName="department" placeholder="Department" />
      <input type="number" formControlName="marks" placeholder="Marks (0-100)" />
      <button type="submit" [disabled]="form.invalid">Submit</button>
    </form>
  `,
})
export class AddStudentComponent {
  private fb = inject(FormBuilder);
  form = this.fb.group({
    studentName: ['', [Validators.required, Validators.minLength(2)]],
    rollNumber: ['', [Validators.required, Validators.pattern(/^[A-Z]{2,4}\d{3,6}$/i)]],
    email: ['', [Validators.required, Validators.email]],
    department: ['CSE', Validators.required],
    marks: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
  });
  onSubmit(): void {
    if (this.form.valid) console.log('Submitting:', this.form.value);
  }
}
