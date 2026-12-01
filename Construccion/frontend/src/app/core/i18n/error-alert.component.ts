import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';

import { ApiError } from '../../shared/models/api-error.model';
import { ErrorMessageService } from './error-message.service';

/** Bootstrap alert for an ApiError that is not tied to a form field. */
@Component({
  selector: 'app-error-alert',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (message(); as text) {
      <div class="alert alert-danger" role="alert">{{ text }}</div>
    }
  `,
})
export class ErrorAlertComponent {
  readonly error = input<ApiError | null>(null);

  private readonly errorMessages = inject(ErrorMessageService);

  protected readonly message = computed(() => {
    const error = this.error();
    return error ? this.errorMessages.messageFor(error) : null;
  });
}
