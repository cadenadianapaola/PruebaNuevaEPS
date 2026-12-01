import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';

import { ErrorMessageService } from '../../../core/i18n/error-message.service';
import { LoginFormComponent } from '../components/login-form.component';
import { LoginRequest } from '../models/auth.model';
import { authActions } from '../state/auth.actions';
import { selectAuthError, selectAuthLoading } from '../state/auth.selectors';

const SESSION_REASON_PREFIX = 'AUTH_TOKEN_';

@Component({
  selector: 'app-login-page',
  imports: [RouterLink, TranslatePipe, LoginFormComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './login.page.html',
})
export class LoginPage {
  private readonly store = inject(Store);
  private readonly errorMessages = inject(ErrorMessageService);
  private readonly queryParams = toSignal(inject(ActivatedRoute).queryParamMap, {
    requireSync: true,
  });

  protected readonly loading = this.store.selectSignal(selectAuthLoading);
  protected readonly error = this.store.selectSignal(selectAuthError);

  protected readonly justRegistered = computed(
    () => this.queryParams().get('registered') === 'true',
  );
  protected readonly sessionMessage = computed(() => {
    const reason = this.queryParams().get('reason');
    return reason?.startsWith(SESSION_REASON_PREFIX)
      ? this.errorMessages.messageFor({ status: 401, code: reason, details: [] })
      : null;
  });

  constructor() {
    this.store.dispatch(authActions.resetStatus());
  }

  protected login(credentials: LoginRequest): void {
    this.store.dispatch(authActions.login({ credentials }));
  }
}
