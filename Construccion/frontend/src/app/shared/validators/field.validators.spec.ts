import { FormControl } from '@angular/forms';

import { digitsOnly, passwordStrength } from './field.validators';

describe('field validators', () => {
  const run = (validator: typeof digitsOnly, value: unknown) => validator(new FormControl(value));

  it('passwordStrength needs a letter and a number but ignores empty values', () => {
    expect(run(passwordStrength, 'abc12345')).toBeNull();
    expect(run(passwordStrength, 'abcdefgh')).toEqual({ passwordStrength: true });
    expect(run(passwordStrength, '12345678')).toEqual({ passwordStrength: true });
    expect(run(passwordStrength, '')).toBeNull();
  });

  it('digitsOnly accepts only digits but ignores empty values', () => {
    expect(run(digitsOnly, '3001234567')).toBeNull();
    expect(run(digitsOnly, '300 123')).toEqual({ digitsOnly: true });
    expect(run(digitsOnly, '+573001234567')).toEqual({ digitsOnly: true });
    expect(run(digitsOnly, '')).toBeNull();
  });
});
