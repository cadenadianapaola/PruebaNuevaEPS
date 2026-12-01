import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';

import { RegisterFormComponent } from '../components/register-form.component';
import { RegisterRequest } from '../models/auth.model';
import { authActions } from '../state/auth.actions';
import { selectAuthError, selectAuthLoading } from '../state/auth.selectors';

@Component({
  selector: 'app-register-page',
  imports: [RouterLink, TranslatePipe, RegisterFormComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './register.page.html',
})
export class RegisterPage {
  private readonly store = inject(Store);

  protected readonly loading = this.store.selectSignal(selectAuthLoading);
  protected readonly error = this.store.selectSignal(selectAuthError);

  constructor() {
    this.store.dispatch(authActions.resetStatus());
  }

  protected register(account: RegisterRequest): void {
    this.store.dispatch(authActions.register({ account }));
  }
}
