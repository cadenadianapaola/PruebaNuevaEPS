import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/** Requires at least one letter and one number. Empty values are left to `required`. */
export const passwordStrength: ValidatorFn = (
  control: AbstractControl,
): ValidationErrors | null => {
  const value: unknown = control.value;
  if (typeof value !== 'string' || value === '') {
    return null;
  }
  return /[A-Za-z]/.test(value) && /\d/.test(value) ? null : { passwordStrength: true };
};

/** Accepts only digits. Empty values are left to `required`. */
export const digitsOnly: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const value: unknown = control.value;
  if (typeof value !== 'string' || value === '') {
    return null;
  }
  return /^\d+$/.test(value) ? null : { digitsOnly: true };
};
