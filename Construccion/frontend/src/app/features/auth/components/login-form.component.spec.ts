import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { provideTestTranslations } from '../../../shared/testing/test-translations';
import { LoginRequest } from '../models/auth.model';
import { LoginFormComponent } from './login-form.component';

describe('LoginFormComponent', () => {
  let fixture: ComponentFixture<LoginFormComponent>;
  let emitted: LoginRequest[];

  const element = () => fixture.nativeElement as HTMLElement;
  const input = (id: string) => element().querySelector<HTMLInputElement>(`#${id}`)!;
  const type = (id: string, value: string) => {
    const control = input(id);
    control.value = value;
    control.dispatchEvent(new Event('input'));
  };
  const submit = () => {
    element().querySelector('form')!.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), ...provideTestTranslations()],
    });
    fixture = TestBed.createComponent(LoginFormComponent);
    emitted = [];
    fixture.componentInstance.submitted.subscribe((value) => emitted.push(value));
    fixture.detectChanges();
  });

  it('labels every control and does not emit while the form is invalid', () => {
    expect(element().querySelector('label[for="login-email"]')?.textContent).toContain(
      'Correo electrónico',
    );
    expect(element().querySelector('label[for="login-password"]')?.textContent).toContain(
      'Contraseña',
    );

    submit();

    expect(emitted).toEqual([]);
    expect(input('login-email').classList).toContain('is-invalid');
    expect(element().querySelector('.invalid-feedback')?.textContent).toContain(
      'Este campo es obligatorio.',
    );
  });

  it('shows the email format validation message', () => {
    type('login-email', 'not-an-email');
    type('login-password', 'abc12345');
    submit();

    expect(emitted).toEqual([]);
    expect(element().querySelector('.invalid-feedback')?.textContent).toContain(
      'correo electrónico válido',
    );
  });

  it('emits the credentials when valid', () => {
    type('login-email', 'ana@example.com');
    type('login-password', 'abc12345');
    submit();

    expect(emitted).toEqual([{ email: 'ana@example.com', password: 'abc12345' }]);
  });

  it('shows an alert for errors without field and disables the button while submitting', () => {
    fixture.componentRef.setInput('error', {
      status: 401,
      code: 'AUTH_INVALID_CREDENTIALS',
      details: [],
    });
    fixture.componentRef.setInput('submitting', true);
    fixture.detectChanges();

    expect(element().querySelector('.alert-danger')?.textContent).toContain(
      'Correo o contraseña incorrectos.',
    );
    expect(element().querySelector<HTMLButtonElement>('button[type="submit"]')?.disabled).toBe(
      true,
    );
  });

  it('assigns backend field errors to the control instead of showing an alert', () => {
    fixture.componentRef.setInput('error', {
      status: 400,
      code: 'VALIDATION_ERROR',
      details: [{ field: 'email', code: 'FIELD_INVALID_EMAIL' }],
    });
    fixture.detectChanges();

    expect(element().querySelector('.alert-danger')).toBeNull();
    expect(input('login-email').classList).toContain('is-invalid');
    expect(element().querySelector('.invalid-feedback')?.textContent).toContain(
      'correo electrónico válido',
    );
  });
});
