import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';

import { ErrorAlertComponent } from '../../../core/i18n/error-alert.component';
import { RequestFormComponent } from '../components/request-form.component';
import { CreateRequestPayload } from '../models/request.model';
import { requestCreatePageActions } from '../state/requests.actions';
import {
  selectCreateError,
  selectCreating,
  selectMedications,
  selectMedicationsError,
  selectMedicationsLoading,
} from '../state/requests.selectors';

@Component({
  selector: 'app-request-create-page',
  imports: [TranslatePipe, ErrorAlertComponent, RequestFormComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './request-create.page.html',
})
export class RequestCreatePage {
  private readonly store = inject(Store);

  protected readonly medications = this.store.selectSignal(selectMedications);
  protected readonly medicationsLoading = this.store.selectSignal(selectMedicationsLoading);
  protected readonly medicationsError = this.store.selectSignal(selectMedicationsError);
  protected readonly creating = this.store.selectSignal(selectCreating);
  protected readonly createError = this.store.selectSignal(selectCreateError);

  constructor() {
    this.store.dispatch(requestCreatePageActions.enter());
  }

  protected submit(payload: CreateRequestPayload): void {
    this.store.dispatch(requestCreatePageActions.submit({ payload }));
  }
}
