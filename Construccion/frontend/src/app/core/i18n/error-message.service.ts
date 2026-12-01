import { Injectable, inject } from '@angular/core';
import { ValidationErrors } from '@angular/forms';
import { TranslateService } from '@ngx-translate/core';

import { ApiError, CLIENT_ERROR_CODES } from '../../shared/models/api-error.model';
import { SERVER_ERROR_KEY } from '../../shared/validators/server-errors';

/** Maps client-side validator keys to `VALIDATION.*` translation keys. */
const VALIDATION_KEYS: Readonly<Record<string, string>> = {
  required: 'VALIDATION.REQUIRED',
  email: 'VALIDATION.EMAIL',
  maxlength: 'VALIDATION.MAX_LENGTH',
  minlength: 'VALIDATION.MIN_LENGTH',
  passwordStrength: 'VALIDATION.PASSWORD_STRENGTH',
  digitsOnly: 'VALIDATION.DIGITS_ONLY',
};

/** The only place that turns backend/client codes into user-facing text. */
@Injectable({ providedIn: 'root' })
export class ErrorMessageService {
  private readonly translate = inject(TranslateService);

  messageFor(error: ApiError): string {
    return this.resolve('ERRORS', error.code, `ERRORS.${CLIENT_ERROR_CODES.UNKNOWN}`);
  }

  fieldMessageFor(code: string): string {
    return this.resolve('FIELD_ERRORS', code, `FIELD_ERRORS.FIELD_INVALID_FORMAT`);
  }

  /** Text for a control: backend field code first, then the first known client validation. */
  controlMessageFor(errors: ValidationErrors): string {
    const serverCode: unknown = errors[SERVER_ERROR_KEY];
    if (typeof serverCode === 'string') {
      return this.fieldMessageFor(serverCode);
    }

    const validatorKey = Object.keys(errors).find((key) => key in VALIDATION_KEYS);
    if (validatorKey === undefined) {
      return this.fieldMessageFor('FIELD_INVALID_FORMAT');
    }
    const detail: unknown = errors[validatorKey];
    const params =
      typeof detail === 'object' && detail !== null
        ? (detail as Record<string, unknown>)
        : undefined;
    return this.translate.instant(VALIDATION_KEYS[validatorKey], params) as string;
  }

  private resolve(group: string, code: string, fallbackKey: string): string {
    const key = `${group}.${code}`;
    const text = this.translate.instant(key) as string;
    return text === key ? (this.translate.instant(fallbackKey) as string) : text;
  }
}
