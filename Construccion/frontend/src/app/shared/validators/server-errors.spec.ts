import { FormControl, FormGroup } from '@angular/forms';

import { SERVER_ERROR_KEY, applyServerErrors, fieldDetails } from './server-errors';

describe('server errors', () => {
  const build = () =>
    new FormGroup({
      email: new FormControl(''),
      telefono: new FormControl({ value: '', disabled: true }),
    });

  it('assigns the backend field code to the matching enabled control and marks it touched', () => {
    const form = build();

    const assigned = applyServerErrors(form, [
      { field: 'email', code: 'FIELD_INVALID_EMAIL' },
      { field: 'telefono', code: 'FIELD_REQUIRED' },
      { field: 'unknown', code: 'FIELD_REQUIRED' },
    ]);

    expect(assigned).toBe(1);
    expect(form.controls.email.errors).toEqual({ [SERVER_ERROR_KEY]: 'FIELD_INVALID_EMAIL' });
    expect(form.controls.email.touched).toBe(true);
    expect(form.controls.telefono.errors).toBeNull();
  });

  it('clears the backend error when the user edits the control', () => {
    const form = build();
    applyServerErrors(form, [{ field: 'email', code: 'FIELD_INVALID_EMAIL' }]);

    form.controls.email.setValue('a@b.co');

    expect(form.controls.email.valid).toBe(true);
  });

  it('only reports details that target a form control', () => {
    expect(
      fieldDetails(build(), [
        { field: 'email', code: 'FIELD_REQUIRED' },
        { field: 'other', code: 'FIELD_REQUIRED' },
      ]),
    ).toEqual([{ field: 'email', code: 'FIELD_REQUIRED' }]);
  });
});
