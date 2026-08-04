import { Component } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-employee-requests',
  standalone: true,
  imports: [MatIconModule],
  templateUrl: './requests.component.html',
  styleUrl: './requests.component.scss',
})
export class EmployeeRequestsComponent {}