import { Component, computed, input } from '@angular/core';

@Component({
  selector: 'app-loading-placeholder',
  standalone: true,
  templateUrl: './loading-placeholder.component.html',
  styleUrl: './loading-placeholder.component.scss',
})
export class LoadingPlaceholderComponent {
  readonly rows = input<number>(5);

  protected readonly rowRange = computed(() =>
    Array.from({ length: this.rows() }, (_, i) => i)
  );
}
