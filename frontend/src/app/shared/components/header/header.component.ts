import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatButtonModule } from '@angular/material/button';
import { MatDividerModule } from '@angular/material/divider';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/services/auth.service';
import { LayoutService } from '../../../core/services/layout.service';
import { Role } from '../../../core/enums/role.enum';
import { ROUTES } from '../../../core/constants/route.constants';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [
    FormsModule,
    MatIconModule,
    MatMenuModule,
    MatButtonModule,
    MatDividerModule,
  ],
  templateUrl: './header.component.html',
  styleUrl: './header.component.scss',
})
export class HeaderComponent {

  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly layout = inject(LayoutService);

  searchQuery = '';

  get userName(): string {
    return this.auth.getCurrentUser()?.employeeName ?? 'User';
  }

  get userEmail(): string {
    return this.auth.getCurrentUser()?.email ?? '';
  }

  get initials(): string {
    const parts = this.userName.trim().split(' ');
    if (parts.length === 1) return parts[0].charAt(0).toUpperCase();
    return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
  }

  get roleLabel(): string {
    switch (this.auth.getRole()) {
      case Role.ADMIN:    return 'Admin';
      case Role.MANAGER:  return 'Manager';
      case Role.EMPLOYEE: return 'Employee';
      default:            return '';
    }
  }

  goToProfile(): void {
    switch (this.auth.getRole()) {
      case Role.ADMIN:    this.router.navigate([ROUTES.ADMIN.PROFILE]);    break;
      case Role.MANAGER:  this.router.navigate([ROUTES.MANAGER.PROFILE]);  break;
      case Role.EMPLOYEE: this.router.navigate([ROUTES.EMPLOYEE.PROFILE]); break;
      default:            this.router.navigate([ROUTES.LOGIN]);
    }
  }

  goToSettings(): void {
    if (this.auth.getRole() === Role.ADMIN) {
      this.router.navigate([ROUTES.ADMIN.SETTINGS]);
    }
    // Settings is a placeholder for non-admin roles
  }

  logout(): void {
    this.auth.logout();
  }
}