import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  // { path: 'home', component: HomeComponent },
  // { path: 'students', component: StudentListComponent },
  // { path: 'students/:id', component: StudentDetailComponent },
  // { path: 'add-student', component: AddStudentComponent },
  { path: '**', redirectTo: 'home' },
];
