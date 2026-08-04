import { Component } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-admin-assets',
  standalone: true,
  imports: [MatIconModule],
  templateUrl: './assets.component.html',
  styleUrl: './assets.component.scss',
})
export class AdminAssetsComponent {}