import { HttpErrorResponse } from '@angular/common/http';

import {
  ApiError,
  ApiErrorResponse,
  CLIENT_ERROR_CODES,
} from '../../shared/models/api-error.model';

export function toApiError(error: HttpErrorResponse): ApiError {
  if (error.status === 0) {
    return { status: 0, code: CLIENT_ERROR_CODES.NETWORK_ERROR, details: [] };
  }

  const body = error.error as Partial<ApiErrorResponse> | null;
  if (body && typeof body.code === 'string') {
    return { status: error.status, code: body.code, details: body.details ?? [] };
  }
  return { status: error.status, code: CLIENT_ERROR_CODES.UNKNOWN, details: [] };
}
