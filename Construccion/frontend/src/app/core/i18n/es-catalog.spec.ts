import es from '../../../../public/assets/i18n/es.json';

const BACKEND_ERROR_CODES = [
  'AUTH_EMAIL_ALREADY_REGISTERED',
  'AUTH_INVALID_CREDENTIALS',
  'AUTH_TOKEN_MISSING',
  'AUTH_TOKEN_INVALID',
  'AUTH_TOKEN_EXPIRED',
  'FORBIDDEN',
  'MEDICATION_NOT_FOUND',
  'REQUEST_NON_POS_DATA_REQUIRED',
  'VALIDATION_ERROR',
  'MALFORMED_REQUEST',
  'METHOD_NOT_ALLOWED',
  'RESOURCE_NOT_FOUND',
  'INTERNAL_ERROR',
  'NETWORK_ERROR',
  'UNKNOWN',
];
const FIELD_ERROR_CODES = [
  'FIELD_REQUIRED',
  'FIELD_INVALID_EMAIL',
  'FIELD_INVALID_SIZE',
  'FIELD_INVALID_FORMAT',
];

describe('es.json catalog', () => {
  it('translates every backend and client error code', () => {
    const errors: Record<string, string> = es.ERRORS;
    BACKEND_ERROR_CODES.forEach((code) => expect(errors[code], code).toBeTruthy());
  });

  it('translates every field error code', () => {
    const fieldErrors: Record<string, string> = es.FIELD_ERRORS;
    FIELD_ERROR_CODES.forEach((code) => expect(fieldErrors[code], code).toBeTruthy());
  });
});
