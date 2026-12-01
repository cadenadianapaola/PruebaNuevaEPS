import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { provideTestTranslations } from '../../../shared/testing/test-translations';
import { RegisterRequest } from '../models/auth.model';
import { RegisterFormComponent } from './register-form.component';

describe('RegisterFormComponent', () => {
  let fixture: ComponentFixture<RegisterFormComponent>;
  let emitted: RegisterRequest[];

  const element = () => fixture.nativeElement as HTMLElement;
  const type = (id: string, value: string) => {
    const control = element().querySelector<HTMLInputElement>(`#${id}`)!;
    control.value = value;
    control.dispatchEvent(new Event('input'));
  };
  const fill = (password: string) => {
    type('register-nombre', 'Ana');
    type('register-email', 'ana@example.com');
    type('register-password', password);
  };
  const submit = () => {
    element().querySelector('form')!.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  };
  const feedback = () => element().querySelector('.invalid-feedback')?.textContent ?? '';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), ...provideTestTranslations()],
    });
    fixture = TestBed.createComponent(RegisterFormComponent);
    emitted = [];
    fixture.componentInstance.submitted.subscribe((value) => emitted.push(value));
    fixture.detectChanges();
  });

  it('requires all fields', () => {
    submit();

    expect(emitted).toEqual([]);
    expect(element().querySelectorAll('.invalid-feedback').length).toBe(3);
  });

  it('rejects passwords that are short or lack a letter or a number', () => {
    fill('abc12');
    submit();
    expect(feedback()).toContain('Mínimo 8 caracteres.');

    type('register-password', 'abcdefgh');
    submit();
    expect(feedback()).toContain('al menos una letra y un número');

    type('register-password', '12345678');
    submit();
    expect(feedback()).toContain('al menos una letra y un número');

    type('register-password', 'a1'.repeat(37));
    submit();
    expect(feedback()).toContain('Máximo 72 caracteres.');
    expect(emitted).toEqual([]);
  });

  it('emits the account when valid', () => {
    fill('abc12345');
    submit();

    expect(emitted).toEqual([{ nombre: 'Ana', email: 'ana@example.com', password: 'abc12345' }]);
  });

  it('shows the backend field error for the email', () => {
    fixture.componentRef.setInput('error', {
      status: 400,
      code: 'VALIDATION_ERROR',
      details: [{ field: 'email', code: 'FIELD_INVALID_EMAIL' }],
    });
    fixture.detectChanges();

    expect(feedback()).toContain('correo electrónico válido');
  });

  it('shows the conflict error as an alert', () => {
    fixture.componentRef.setInput('error', {
      status: 409,
      code: 'AUTH_EMAIL_ALREADY_REGISTERED',
      details: [],
    });
    fixture.detectChanges();

    expect(element().querySelector('.alert-danger')?.textContent).toContain('Ya existe una cuenta');
  });
});
