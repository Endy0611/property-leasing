/** Shapes of the API responses (see property-leasing-api model/dto/response). */

export interface ApiEnvelope<T> {
  success: boolean;
  message?: string | null;
  data: T;
  timestamp?: string;
}

export interface FieldError {
  field: string;
  message: string;
}

export interface ApiErrorBody {
  success: false;
  code: number;
  message: string;
  fieldErrors?: FieldError[];
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface CurrentUser {
  id: number;
  email: string;
  fullName: string;
  agentId: number | null;
  roles: string[];
  permissions: string[];
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: CurrentUser;
}

/** A generic record as returned by the resource endpoints. */
export type RecordData = Record<string, unknown> & { id: number };

/** Result of a server-side API call. Errors never throw: the page decides how to show them. */
export type ApiResult<T> =
  | { ok: true; data: T; message?: string | null }
  | { ok: false; status: number; message: string; fieldErrors: Record<string, string> };

/** State returned by server actions to forms. */
export interface ActionState {
  ok?: boolean;
  message?: string;
  fieldErrors?: Record<string, string>;
  values?: Record<string, string>;
}
