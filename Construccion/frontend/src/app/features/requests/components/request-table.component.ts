import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';

import { MedicationRequest } from '../models/request.model';

@Component({
  selector: 'app-request-table',
  imports: [DatePipe, TranslatePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './request-table.component.html',
})
export class RequestTableComponent {
  readonly requests = input<MedicationRequest[]>([]);
}
