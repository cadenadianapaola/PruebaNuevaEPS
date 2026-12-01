import { createActionGroup, emptyProps, props } from '@ngrx/store';

import { ApiError } from '../../../shared/models/api-error.model';
import {
  LoginRequest,
  LoginResponse,
  RegisterRequest,
  RegisterResponse,
} from '../models/auth.model';

export const authActions = createActionGroup({
  source: 'Auth Page',
  events: {
    Login: props<{ credentials: LoginRequest }>(),
    Register: props<{ account: RegisterRequest }>(),
    'Reset Status': emptyProps(),
  },
});

export const authApiActions = createActionGroup({
  source: 'Auth API',
  events: {
    'Login Success': props<{ response: LoginResponse }>(),
    'Login Failure': props<{ error: ApiError }>(),
    'Register Success': props<{ user: RegisterResponse }>(),
    'Register Failure': props<{ error: ApiError }>(),
  },
});
