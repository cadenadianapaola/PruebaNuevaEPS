import { Signal, computed, effect } from '@angular/core';
import { AbstractControl } from '@angular/forms';

import { ApiError, ApiErrorDetail } from '../models/api-error.model';

/** Key used in `control.errors` to carry the field error code returned by the backend. */
export const SERVER_ERROR_KEY = 'server';

/** Details that target an enabled control of the form. */
export function fieldDetails(form: AbstractControl, details: ApiErrorDetail[]): ApiErrorDetail[] {
  return details.filter((detail) => {
    const control = form.get(detail.field);
    return control !== null && control.enabled;
  });
}

/** Assigns each backend field error to its control and returns how many were assigned. */
export function applyServerErrors(form: AbstractControl, details: ApiErrorDetail[]): number {
  const matching = fieldDetails(form, details);
  for (const detail of matching) {
    const control = form.get(detail.field);
    control?.setErrors({ [SERVER_ERROR_KEY]: detail.code });
    control?.markAsTouched();
  }
  return matching.length;
}

/**
 * Pushes backend field errors into the form whenever `error` changes (injection context required).
 * Returns the error to show in an alert: only those that do not target any field.
 */
export function bindServerErrors(
  form: AbstractControl,
  error: () => ApiError | null,
): Signal<ApiError | null> {
  effect(() => {
    const current = error();
    if (current) {
      applyServerErrors(form, current.details);
    }
  });
  return computed(() => {
    const current = error();
    return current && fieldDetails(form, current.details).length === 0 ? current : null;
  });
}
