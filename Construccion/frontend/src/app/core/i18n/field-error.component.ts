import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { AbstractControl } from '@angular/forms';

import { showsError, trackControl } from '../../shared/validators/control-state';
import { ErrorMessageService } from './error-message.service';

/** Bootstrap feedback text for a form control, resolved through ErrorMessageService. */
@Component({
  selector: 'app-field-error',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (message(); as text) {
      <div class="invalid-feedback d-block">{{ text }}</div>
    }
  `,
})
export class FieldErrorComponent {
  readonly control = input.required<AbstractControl>();

  private readonly errorMessages = inject(ErrorMessageService);
  private readonly version = trackControl(() => this.control());

  protected readonly message = computed(() => {
    this.version();
    const control = this.control();
    return showsError(control) && control.errors
      ? this.errorMessages.controlMessageFor(control.errors)
      : null;
  });
}
