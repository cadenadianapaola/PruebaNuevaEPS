import { TestBed } from '@angular/core/testing';
import { TranslateService, provideTranslateService } from '@ngx-translate/core';

import { ErrorMessageService } from './error-message.service';

describe('ErrorMessageService', () => {
  let service: ErrorMessageService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideTranslateService({ lang: 'es', fallbackLang: 'es' })],
    });
    TestBed.inject(TranslateService).setTranslation('es', {
      ERRORS: {
        AUTH_INVALID_CREDENTIALS: 'Credenciales incorrectas',
        UNKNOWN: 'Error desconocido',
      },
      FIELD_ERRORS: { FIELD_REQUIRED: 'Obligatorio', FIELD_INVALID_FORMAT: 'Formato inválido' },
      VALIDATION: { REQUIRED: 'Requerido', MIN_LENGTH: 'Mínimo {{requiredLength}}' },
    });
    service = TestBed.inject(ErrorMessageService);
  });

  it('resolves control errors: backend code first, then client validators with params', () => {
    expect(service.controlMessageFor({ server: 'FIELD_REQUIRED', required: true })).toBe(
      'Obligatorio',
    );
    expect(service.controlMessageFor({ required: true })).toBe('Requerido');
    expect(service.controlMessageFor({ minlength: { requiredLength: 8, actualLength: 3 } })).toBe(
      'Mínimo 8',
    );
    expect(service.controlMessageFor({ somethingElse: true })).toBe('Formato inválido');
  });

  it('translates a known backend code', () => {
    expect(service.messageFor({ status: 401, code: 'AUTH_INVALID_CREDENTIALS', details: [] })).toBe(
      'Credenciales incorrectas',
    );
  });

  it('falls back to the unknown message when the code has no translation', () => {
    expect(service.messageFor({ status: 500, code: 'SOMETHING_NEW', details: [] })).toBe(
      'Error desconocido',
    );
  });

  it('translates field level codes and falls back to the invalid format message', () => {
    expect(service.fieldMessageFor('FIELD_REQUIRED')).toBe('Obligatorio');
    expect(service.fieldMessageFor('FIELD_NOT_TRANSLATED')).toBe('Formato inválido');
  });
});
