import { Component } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-admin-employees',
  standalone: true,
  imports: [MatIconModule],
  templateUrl: './employees.component.html',
  styleUrl: './employees.component.scss',
})
export class AdminEmployeesComponent {}