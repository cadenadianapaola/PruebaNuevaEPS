import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { provideTestTranslations } from '../../../shared/testing/test-translations';
import { Medication } from '../models/medication.model';
import { CreateRequestPayload } from '../models/request.model';
import { RequestFormComponent } from './request-form.component';

describe('RequestFormComponent', () => {
  const pos: Medication = { id: 1, nombre: 'Acetaminofén', esPos: true };
  const noPos: Medication = { id: 2, nombre: 'Adalimumab', esPos: false };

  let fixture: ComponentFixture<RequestFormComponent>;
  let emitted: CreateRequestPayload[];

  const element = () => fixture.nativeElement as HTMLElement;
  const field = (id: string) => element().querySelector<HTMLInputElement>(`#${id}`);
  const type = (id: string, value: string) => {
    const control = field(id)!;
    control.value = value;
    control.dispatchEvent(new Event('input'));
  };
  const select = (id: number | null) => {
    const control = field('request-medication') as unknown as HTMLSelectElement;
    control.selectedIndex = id === null ? 0 : [pos, noPos].findIndex((m) => m.id === id) + 1;
    control.dispatchEvent(new Event('change'));
    fixture.detectChanges();
  };
  const submit = () => {
    element().querySelector('form')!.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  };
  const fillNonPos = (values: Partial<Record<string, string>> = {}) => {
    const data = {
      'request-order': 'ORD-1',
      'request-address': 'Calle 1 # 2-3',
      'request-phone': '3001234567',
      'request-email': 'ana@example.com',
      ...values,
    };
    Object.entries(data).forEach(([id, value]) => type(id, value ?? ''));
  };
  const extraFields = ['request-order', 'request-address', 'request-phone', 'request-email'];

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), ...provideTestTranslations()],
    });
    fixture = TestBed.createComponent(RequestFormComponent);
    emitted = [];
    fixture.componentInstance.submitted.subscribe((value) => emitted.push(value));
    fixture.componentRef.setInput('medications', [pos, noPos]);
    fixture.detectChanges();
  });

  it('lists the medications with their POS type and keeps the extra section hidden', () => {
    const options = Array.from(element().querySelectorAll('option')).map((option) =>
      option.textContent?.trim(),
    );

    expect(options).toContain('Acetaminofén (POS)');
    expect(options).toContain('Adalimumab (NO POS)');
    extraFields.forEach((id) => expect(field(id)).toBeNull());
  });

  it('requires a medication', () => {
    submit();

    expect(emitted).toEqual([]);
    expect(element().querySelector('.invalid-feedback')?.textContent).toContain('obligatorio');
  });

  it('submits a POS medication with only the medication id', () => {
    select(1);
    submit();

    expect(emitted).toEqual([{ medicamentoId: 1 }]);
  });

  it('shows the NO POS fields as required when a NO POS medication is selected', () => {
    select(2);

    extraFields.forEach((id) => expect(field(id)).not.toBeNull());

    submit();
    expect(emitted).toEqual([]);
    expect(element().querySelectorAll('.invalid-feedback').length).toBe(4);
  });

  it('validates the NO POS field rules', () => {
    select(2);

    fillNonPos({
      'request-phone': '12ab',
      'request-email': 'bad',
      'request-order': 'x'.repeat(51),
    });
    submit();

    const messages = Array.from(element().querySelectorAll('.invalid-feedback')).map(
      (e) => e.textContent,
    );
    expect(emitted).toEqual([]);
    expect(messages.join('|')).toContain('Máximo 50 caracteres.');
    expect(messages.join('|')).toContain('Ingresa solo números.');
    expect(messages.join('|')).toContain('correo electrónico válido');

    fillNonPos({ 'request-phone': '123456' });
    submit();
    expect(element().textContent).toContain('Mínimo 7 caracteres.');
    expect(emitted).toEqual([]);
  });

  it('submits all the extra data trimmed for a NO POS medication', () => {
    select(2);
    fillNonPos({ 'request-order': '  ORD-1  ' });
    submit();

    expect(emitted).toEqual([
      {
        medicamentoId: 2,
        numeroOrden: 'ORD-1',
        direccion: 'Calle 1 # 2-3',
        telefono: '3001234567',
        correoElectronico: 'ana@example.com',
      },
    ]);
  });

  it('hides the extra section, drops its validators and does not send it when going back to POS', () => {
    select(2);
    fillNonPos();
    select(1);

    extraFields.forEach((id) => expect(field(id)).toBeNull());

    submit();
    expect(emitted).toEqual([{ medicamentoId: 1 }]);
  });

  it('clears the data entered for NO POS once it is hidden', () => {
    select(2);
    fillNonPos();
    select(1);
    select(2);

    expect(field('request-order')?.value).toBe('');
    expect(field('request-phone')?.value).toBe('');
  });

  it('shows backend errors on the NO POS fields', () => {
    select(2);
    fixture.componentRef.setInput('error', {
      status: 400,
      code: 'REQUEST_NON_POS_DATA_REQUIRED',
      details: [
        { field: 'telefono', code: 'FIELD_REQUIRED' },
        { field: 'direccion', code: 'FIELD_INVALID_SIZE' },
      ],
    });
    fixture.detectChanges();

    expect(field('request-phone')?.classList).toContain('is-invalid');
    expect(field('request-address')?.classList).toContain('is-invalid');
    expect(element().querySelector('.alert-danger')).toBeNull();
    expect(element().textContent).toContain('La longitud del valor no es válida.');
  });

  it('disables the submit button while submitting', () => {
    fixture.componentRef.setInput('submitting', true);
    fixture.detectChanges();

    expect(element().querySelector<HTMLButtonElement>('button[type="submit"]')?.disabled).toBe(
      true,
    );
  });

  it('warns when there are no medications and blocks the submission', () => {
    fixture.componentRef.setInput('medications', []);
    fixture.detectChanges();

    expect(element().querySelector('.alert-info')?.textContent).toContain(
      'No hay medicamentos disponibles',
    );
    expect(element().querySelector<HTMLButtonElement>('button[type="submit"]')?.disabled).toBe(
      true,
    );
  });
});
