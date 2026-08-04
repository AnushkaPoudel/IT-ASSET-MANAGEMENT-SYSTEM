import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatIconModule } from '@angular/material/icon';
import { MatSlideToggleModule, MatSlideToggleChange } from '@angular/material/slide-toggle';
import { MatDividerModule } from '@angular/material/divider';

import { AuthService } from '../../../core/services/auth.service';
import { StorageService } from '../../../core/services/storage.service';
import { NotificationService } from '../../../core/services/notification.service';

interface NotificationPreferences {
  newRequestAlerts: boolean;
  warrantyExpiryAlerts: boolean;
  damagedAssetAlerts: boolean;
}

const PREFERENCES_KEY = 'admin_notification_preferences';

const DEFAULT_PREFERENCES: NotificationPreferences = {
  newRequestAlerts: true,
  warrantyExpiryAlerts: true,
  damagedAssetAlerts: true,
};

@Component({
  selector: 'app-admin-settings',
  standalone: true,
  imports: [MatIconModule, MatSlideToggleModule, MatDividerModule],
  templateUrl: './settings.component.html',
  styleUrl: './settings.component.scss',
})
export class AdminSettingsComponent implements OnInit {

  private readonly storage = inject(StorageService);
  private readonly notification = inject(NotificationService);

  private readonly currentUser = toSignal(inject(AuthService).currentUser$);

  readonly employeeName = computed(() => this.currentUser()?.employeeName ?? '');
  readonly employeeCode = computed(() => this.currentUser()?.employeeCode ?? '');
  readonly email = computed(() => this.currentUser()?.email ?? '');
  readonly role = computed(() => this.currentUser()?.role ?? '');

  readonly preferences = signal<NotificationPreferences>(DEFAULT_PREFERENCES);

  ngOnInit(): void {
    const saved = this.storage.getObject<NotificationPreferences>(PREFERENCES_KEY);
    if (saved) this.preferences.set({ ...DEFAULT_PREFERENCES, ...saved });
  }

  onToggle(key: keyof NotificationPreferences, event: MatSlideToggleChange): void {
    const updated = { ...this.preferences(), [key]: event.checked };
    this.preferences.set(updated);
    this.storage.setObject(PREFERENCES_KEY, updated);
    this.notification.success('Preference saved.');
  }
}
