import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';

import { AuthService } from '../../../core/services/auth.service';
import { LayoutService } from '../../../core/services/layout.service';
import { NavigationItem } from '../../interfaces/navigation-item.interface';
import {
  ADMIN_NAVIGATION,
  EMPLOYEE_NAVIGATION,
  MANAGER_NAVIGATION,
} from '../../../core/config/navigation.config';
import { Role } from '../../../core/enums/role.enum';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [
    RouterLink,
    RouterLinkActive,
    MatIconModule,
    MatButtonModule,
    MatTooltipModule,
  ],
  host: {
    '[class.collapsed]': 'layout.sidebarCollapsed()',
    '[class.mobile-open]': 'layout.mobileSidebarOpen()',
  },
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.scss',
})
export class SidebarComponent {

  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly layout = inject(LayoutService);

  readonly navigation = computed<NavigationItem[]>(() => {

    switch (this.auth.getRole()) {

      case Role.ADMIN:
        return ADMIN_NAVIGATION;

      case Role.MANAGER:
        return MANAGER_NAVIGATION;

      default:
        return EMPLOYEE_NAVIGATION;

    }

  });

  logout(): void {
    this.auth.logout();
  }

  isActive(route: string): boolean {
    return this.router.url.startsWith(route);
  }

  /** Nav-item clicks should always close the mobile drawer; a no-op on desktop. */
  onNavClick(): void {
    this.layout.closeMobileSidebar();
  }

}