export interface ApiErrorDetail {
  field: string;
  code: string;
}

/** Error body returned by the backend: it carries codes only, never messages. */
export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  code: string;
  path: string;
  details: ApiErrorDetail[];
}

/** Normalized error used across the app. `code` is resolved to text through i18n. */
export interface ApiError {
  status: number;
  code: string;
  details: ApiErrorDetail[];
}

export const CLIENT_ERROR_CODES = {
  NETWORK_ERROR: 'NETWORK_ERROR',
  UNKNOWN: 'UNKNOWN',
} as const;
