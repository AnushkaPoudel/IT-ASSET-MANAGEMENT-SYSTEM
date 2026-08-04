import { Component, computed, input, output } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatAutocompleteModule, MatAutocompleteSelectedEvent } from '@angular/material/autocomplete';
import { MatIconModule } from '@angular/material/icon';

import { AssetResponse } from '../../../core/models/response/asset-response.model';

@Component({
  selector: 'app-asset-autocomplete',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatAutocompleteModule,
    MatIconModule,
  ],
  templateUrl: './asset-autocomplete.component.html',
  styleUrl: './asset-autocomplete.component.scss',
})
export class AssetAutocompleteComponent {
  readonly assets = input.required<AssetResponse[]>();
  readonly label = input<string>('Asset');
  readonly disabled = input<boolean>(false);
  readonly invalid = input<boolean>(false);
  readonly errorMessage = input<string>('');
  readonly emptyHint = input<string>('');

  readonly assetSelected = output<AssetResponse | null>();

  readonly searchControl = new FormControl('');
  private readonly searchTerm = toSignal(this.searchControl.valueChanges, { initialValue: '' });

  readonly filteredAssets = computed(() => {
    const term = (this.searchTerm() ?? '').toString().toLowerCase().trim();
    const all = this.assets();

    if (!term) return all;

    return all.filter(a =>
      a.assetCode.toLowerCase().includes(term) ||
      a.assetName.toLowerCase().includes(term) ||
      (a.brand ?? '').toLowerCase().includes(term) ||
      (a.model ?? '').toLowerCase().includes(term)
    );
  });

  displayAsset(asset: AssetResponse | string | null): string {
    if (!asset || typeof asset === 'string') return '';
    return `${asset.assetCode} — ${asset.assetName}${asset.brand ? ' (' + asset.brand + ')' : ''}`;
  }

  onOptionSelected(event: MatAutocompleteSelectedEvent): void {
    this.assetSelected.emit(event.option.value as AssetResponse);
  }

  onBlur(): void {
    // If the typed text doesn't match a selected asset's label, treat the field as cleared
    // rather than silently submitting a stale selection.
    const value = this.searchControl.value;
    if (value && typeof value === 'string') {
      const match = this.assets().find(a => this.displayAsset(a) === value);
      if (!match) {
        this.searchControl.setValue('');
        this.assetSelected.emit(null);
      }
    }
  }
}
