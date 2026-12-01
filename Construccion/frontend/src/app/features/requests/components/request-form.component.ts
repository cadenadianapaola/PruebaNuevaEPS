import {
  ChangeDetectionStrategy,
  Component,
  computed,
  inject,
  input,
  output,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';

import { ErrorAlertComponent } from '../../../core/i18n/error-alert.component';
import { FieldErrorComponent } from '../../../core/i18n/field-error.component';
import { InvalidFeedbackDirective } from '../../../shared/directives/invalid-feedback.directive';
import { ApiError } from '../../../shared/models/api-error.model';
import { digitsOnly } from '../../../shared/validators/field.validators';
import { bindServerErrors } from '../../../shared/validators/server-errors';
import { Medication } from '../models/medication.model';
import { CreateRequestPayload } from '../models/request.model';

type ExtraDataField = 'numeroOrden' | 'direccion' | 'telefono' | 'correoElectronico';

const EXTRA_DATA_VALIDATORS: Record<ExtraDataField, ValidatorFn[]> = {
  numeroOrden: [Validators.required, Validators.maxLength(50)],
  direccion: [Validators.required, Validators.maxLength(200)],
  telefono: [Validators.required, digitsOnly, Validators.minLength(7), Validators.maxLength(15)],
  correoElectronico: [Validators.required, Validators.email, Validators.maxLength(150)],
};
const EXTRA_DATA_FIELDS = Object.keys(EXTRA_DATA_VALIDATORS) as ExtraDataField[];

@Component({
  selector: 'app-request-form',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    TranslatePipe,
    ErrorAlertComponent,
    FieldErrorComponent,
    InvalidFeedbackDirective,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './request-form.component.html',
})
export class RequestFormComponent {
  readonly medications = input<Medication[]>([]);
  readonly submitting = input(false);
  readonly error = input<ApiError | null>(null);
  readonly submitted = output<CreateRequestPayload>();

  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly form = this.fb.group({
    medicamentoId: this.fb.control<number | null>(null, Validators.required),
    numeroOrden: [''],
    direccion: [''],
    telefono: [''],
    correoElectronico: [''],
  });

  private readonly selectedId = signal<number | null>(null);

  protected readonly selected = computed(
    () => this.medications().find((medication) => medication.id === this.selectedId()) ?? null,
  );
  protected readonly requiresExtraData = computed(() => this.selected()?.esPos === false);
  protected readonly alertError = bindServerErrors(this.form, () => this.error());

  constructor() {
    this.setExtraDataRequired(false);
    this.form.controls.medicamentoId.valueChanges
      .pipe(takeUntilDestroyed())
      .subscribe((id) => this.onMedicationChange(id));
  }

  protected submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      return;
    }

    const { medicamentoId, numeroOrden, direccion, telefono, correoElectronico } =
      this.form.getRawValue();
    if (medicamentoId === null) {
      return;
    }
    this.submitted.emit(
      this.requiresExtraData()
        ? {
            medicamentoId,
            numeroOrden: numeroOrden.trim(),
            direccion: direccion.trim(),
            telefono: telefono.trim(),
            correoElectronico: correoElectronico.trim(),
          }
        : { medicamentoId },
    );
  }

  private onMedicationChange(id: number | null): void {
    this.selectedId.set(id);
    this.setExtraDataRequired(this.requiresExtraData());
  }

  /** Adds validators and enables the NO POS controls, or clears, resets and disables them. */
  private setExtraDataRequired(required: boolean): void {
    for (const name of EXTRA_DATA_FIELDS) {
      const control = this.form.controls[name];
      if (required) {
        control.setValidators(EXTRA_DATA_VALIDATORS[name]);
        control.enable();
      } else {
        control.clearValidators();
        control.reset('');
        control.disable();
      }
      control.updateValueAndValidity();
    }
  }
}
