import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';

import { AssetResponse } from '../../../core/models/response/asset-response.model';
import { AssetStatus } from '../../../core/enums/asset-status.enum';

const CATEGORY_ICONS: Record<string, string> = {
  LAPTOP: 'laptop_mac',
  DESKTOP: 'desktop_windows',
  WORKSTATION: 'desktop_windows',
  MONITOR: 'monitor',
  KEYBOARD: 'keyboard',
  MOUSE: 'mouse',
  DOCKING_STATION: 'dock',
  HEADSET: 'headset_mic',
  SPEAKER: 'speaker',
  WEBCAM: 'videocam',
  PRINTER: 'print',
  SCANNER: 'scanner',
  PROJECTOR: 'videocam',
  MOBILE_PHONE: 'smartphone',
  TABLET: 'tablet_mac',
  NETWORK_DEVICE: 'router',
  SERVER: 'dns',
  STORAGE_DEVICE: 'storage',
  SOFTWARE_LICENSE: 'key',
  ACCESSORY: 'cable',
  OTHER: 'devices_other',
};

@Component({
  selector: 'app-view-asset-dialog',
  standalone: true,
  imports: [
    DatePipe,
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    MatDividerModule,
  ],
  templateUrl: './view-asset-dialog.component.html',
  styleUrl: './view-asset-dialog.component.scss',
})
export class ViewAssetDialogComponent {
  readonly dialogRef = inject(MatDialogRef<ViewAssetDialogComponent>);
  readonly asset: AssetResponse = inject(MAT_DIALOG_DATA);

  get categoryIcon(): string {
    return CATEGORY_ICONS[this.asset.category] ?? 'devices_other';
  }

  get categoryLabel(): string {
    return this.asset.category
      .toLowerCase()
      .split('_')
      .map(w => w.charAt(0).toUpperCase() + w.slice(1))
      .join(' ');
  }

  get statusLabel(): string {
    const map: Record<AssetStatus, string> = {
      [AssetStatus.AVAILABLE]:    'Available',
      [AssetStatus.ASSIGNED]:     'Assigned',
      [AssetStatus.UNDER_REPAIR]: 'Under Repair',
      [AssetStatus.DAMAGED]:      'Damaged',
      [AssetStatus.RETIRED]:      'Retired',
    };
    return map[this.asset.status] ?? this.asset.status;
  }
}
