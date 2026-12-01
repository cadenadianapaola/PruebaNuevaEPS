import { ChangeDetectionStrategy, Component, inject, input, output } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';

import { ErrorAlertComponent } from '../../../core/i18n/error-alert.component';
import { FieldErrorComponent } from '../../../core/i18n/field-error.component';
import { InvalidFeedbackDirective } from '../../../shared/directives/invalid-feedback.directive';
import { ApiError } from '../../../shared/models/api-error.model';
import { bindServerErrors } from '../../../shared/validators/server-errors';
import { LoginRequest } from '../models/auth.model';

@Component({
  selector: 'app-login-form',
  imports: [
    ReactiveFormsModule,
    TranslatePipe,
    ErrorAlertComponent,
    FieldErrorComponent,
    InvalidFeedbackDirective,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './login-form.component.html',
})
export class LoginFormComponent {
  readonly submitting = input(false);
  readonly error = input<ApiError | null>(null);
  readonly submitted = output<LoginRequest>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    password: ['', [Validators.required]],
  });

  protected readonly alertError = bindServerErrors(this.form, () => this.error());

  protected submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      return;
    }
    this.submitted.emit(this.form.getRawValue());
  }
}
