import { Component, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule } from '@angular/material/dialog';

@Component({
  selector: 'app-material-dashboard',
  standalone: true,
  imports: [
    CommonModule, MatToolbarModule, MatSidenavModule, MatTableModule,
    MatPaginatorModule, MatSortModule, MatFormFieldModule, MatInputModule,
    MatButtonModule, MatDialogModule,
  ],
  template: `
    <mat-toolbar color="primary">
      <span>Student Management Dashboard</span>
      <span style="flex:1"></span>
      <button mat-raised-button color="accent">+ Add Student</button>
    </mat-toolbar>
    <mat-sidenav-container style="height: calc(100vh - 64px);">
      <mat-sidenav mode="side" opened style="width:200px;padding:16px;">
        <button mat-button>Dashboard</button><br />
        <button mat-button>Students</button><br />
        <button mat-button>Courses</button>
      </mat-sidenav>
      <mat-sidenav-content style="padding:20px;">
        <mat-form-field appearance="outline">
          <mat-label>Search Students</mat-label>
          <input matInput (keyup)="applyFilter($event)" />
        </mat-form-field>
        <table mat-table [dataSource]="dataSource" matSort style="width:100%;">
          <ng-container matColumnDef="studentID"><th mat-header-cell *matHeaderCellDef mat-sort-header>ID</th><td mat-cell *matCellDef="let s">{{ s.studentID }}</td></ng-container>
          <ng-container matColumnDef="studentName"><th mat-header-cell *matHeaderCellDef mat-sort-header>Name</th><td mat-cell *matCellDef="let s">{{ s.studentName }}</td></ng-container>
          <ng-container matColumnDef="department"><th mat-header-cell *matHeaderCellDef mat-sort-header>Dept</th><td mat-cell *matCellDef="let s">{{ s.department }}</td></ng-container>
          <ng-container matColumnDef="marks"><th mat-header-cell *matHeaderCellDef mat-sort-header>Marks</th><td mat-cell *matCellDef="let s">{{ s.marks }}</td></ng-container>
          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr mat-row *matRowDef="let row; columns: displayedColumns;"></tr>
        </table>
        <mat-paginator [pageSizeOptions]="[5, 10, 20]" showFirstLastButtons></mat-paginator>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
})
export class MaterialDashboardComponent {
  displayedColumns = ['studentID', 'studentName', 'department', 'marks'];
  dataSource = new MatTableDataSource([
    { studentID: 1, studentName: 'Aarav Sharma', department: 'CSE', marks: 88 },
    { studentID: 2, studentName: 'Priya Nair', department: 'ECE', marks: 92 },
  ]);
  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  applyFilter(event: Event): void {
    this.dataSource.filter = (event.target as HTMLInputElement).value.trim().toLowerCase();
  }
}
