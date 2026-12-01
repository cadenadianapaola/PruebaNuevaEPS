import { Signal, effect, signal } from '@angular/core';
import { AbstractControl } from '@angular/forms';

/** Signal that ticks whenever the control changes value, status or touched state. */
export function trackControl(control: () => AbstractControl): Signal<number> {
  const version = signal(0);
  effect((onCleanup) => {
    const subscription = control().events.subscribe(() => version.update((value) => value + 1));
    onCleanup(() => subscription.unsubscribe());
  });
  return version;
}

export function showsError(control: AbstractControl): boolean {
  return control.invalid && control.touched;
}
