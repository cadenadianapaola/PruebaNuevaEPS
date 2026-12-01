import { ChangeDetectionStrategy, Component, inject, input, output } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';

import { ErrorAlertComponent } from '../../../core/i18n/error-alert.component';
import { FieldErrorComponent } from '../../../core/i18n/field-error.component';
import { InvalidFeedbackDirective } from '../../../shared/directives/invalid-feedback.directive';
import { ApiError } from '../../../shared/models/api-error.model';
import { passwordStrength } from '../../../shared/validators/field.validators';
import { bindServerErrors } from '../../../shared/validators/server-errors';
import { RegisterRequest } from '../models/auth.model';

@Component({
  selector: 'app-register-form',
  imports: [
    ReactiveFormsModule,
    TranslatePipe,
    ErrorAlertComponent,
    FieldErrorComponent,
    InvalidFeedbackDirective,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './register-form.component.html',
})
export class RegisterFormComponent {
  readonly submitting = input(false);
  readonly error = input<ApiError | null>(null);
  readonly submitted = output<RegisterRequest>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    password: [
      '',
      [Validators.required, Validators.minLength(8), Validators.maxLength(72), passwordStrength],
    ],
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
