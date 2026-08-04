import { Component } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-employee-history',
  standalone: true,
  imports: [MatIconModule],
  templateUrl: './history.component.html',
  styleUrl: './history.component.scss',
})
export class EmployeeHistoryComponent {}