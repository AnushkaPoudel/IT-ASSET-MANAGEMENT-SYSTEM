import { inject, Injectable } from '@angular/core';
import { ToastrService } from 'ngx-toastr';
import { TOAST_DURATION_MS } from '../constants/app.constants';

@Injectable({ providedIn: 'root' })
export class NotificationService {

  private readonly toastr = inject(ToastrService);

  private readonly config = {
    timeOut: TOAST_DURATION_MS,
    progressBar: true,
    closeButton: true,
  };

  success(message: string, title = 'Success'): void {
    this.toastr.success(message, title, this.config);
  }

  error(message: string, title = 'Error'): void {
    this.toastr.error(message, title, this.config);
  }

  warning(message: string, title = 'Warning'): void {
    this.toastr.warning(message, title, this.config);
  }

  info(message: string, title = 'Info'): void {
    this.toastr.info(message, title, this.config);
  }
}
