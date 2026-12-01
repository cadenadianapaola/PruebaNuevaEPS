import { Directive, computed, input } from '@angular/core';
import { AbstractControl } from '@angular/forms';

import { showsError, trackControl } from '../validators/control-state';

/** Marks a form element as invalid (Bootstrap `is-invalid`) once its control shows an error. */
@Directive({
  selector: '[appInvalidFeedback]',
  host: {
    '[class.is-invalid]': 'invalid()',
    '[attr.aria-invalid]': 'invalid()',
  },
})
export class InvalidFeedbackDirective {
  readonly control = input.required<AbstractControl>({ alias: 'appInvalidFeedback' });

  private readonly version = trackControl(() => this.control());

  protected readonly invalid = computed(() => {
    this.version();
    return showsError(this.control());
  });
}
