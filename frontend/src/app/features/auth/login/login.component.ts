import { Component, inject } from '@angular/core';
import { AsyncPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { APP_NAME } from '../../../core/constants/app.constants';
import { ROUTES } from '../../../core/constants/route.constants';
import { Role } from '../../../core/enums/role.enum';
import { AuthService } from '../../../core/services/auth.service';
import { LoadingService } from '../../../core/services/loading.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    AsyncPipe,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss',
})
export class LoginComponent {

  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly loading = inject(LoadingService);

  protected readonly appName = APP_NAME;
  protected readonly routes = ROUTES;

  protected hidePassword = true;

  protected readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.auth.login(this.form.getRawValue()).subscribe({
      next: () => this.redirectByRole(),
      error: () => {
        // Error handling is performed by ErrorInterceptor.
      },
    });
  }

  private redirectByRole(): void {
    const role = this.auth.getRole();

    switch (role) {
      case Role.ADMIN:
        this.router.navigateByUrl(ROUTES.ADMIN.DASHBOARD);
        break;

      case Role.MANAGER:
        this.router.navigateByUrl(ROUTES.MANAGER.DASHBOARD);
        break;

      case Role.EMPLOYEE:
      default:
        this.router.navigateByUrl(ROUTES.EMPLOYEE.DASHBOARD);
        break;
    }
  }
}