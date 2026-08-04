import { Injectable, signal } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class LayoutService {

  readonly sidebarCollapsed = signal(false);

  readonly mobileSidebarOpen = signal(false);

  readonly pageTitle = signal('');

  readonly breadcrumb = signal<string[]>([]);

  toggleSidebar(): void {
    this.sidebarCollapsed.update(value => !value);
  }

  openMobileSidebar(): void {
    this.mobileSidebarOpen.set(true);
  }

  closeMobileSidebar(): void {
    this.mobileSidebarOpen.set(false);
  }

  setPageTitle(title: string): void {
    this.pageTitle.set(title);
  }

  setBreadcrumb(items: string[]): void {
    this.breadcrumb.set(items);
  }

}