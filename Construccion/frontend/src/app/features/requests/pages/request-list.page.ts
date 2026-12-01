import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import {
  NgbPagination,
  NgbPaginationNext,
  NgbPaginationPrevious,
} from '@ng-bootstrap/ng-bootstrap/pagination';
import { Store } from '@ngrx/store';
import { TranslatePipe } from '@ngx-translate/core';

import { ErrorAlertComponent } from '../../../core/i18n/error-alert.component';
import { RequestTableComponent } from '../components/request-table.component';
import { requestListPageActions } from '../state/requests.actions';
import {
  selectAllRequests,
  selectListError,
  selectListLoading,
  selectPagination,
} from '../state/requests.selectors';

export const PAGE_SIZE_OPTIONS: readonly number[] = [10, 20, 50];

@Component({
  selector: 'app-request-list-page',
  imports: [
    RouterLink,
    TranslatePipe,
    NgbPagination,
    NgbPaginationPrevious,
    NgbPaginationNext,
    ErrorAlertComponent,
    RequestTableComponent,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './request-list.page.html',
})
export class RequestListPage {
  private readonly store = inject(Store);
  private readonly queryParams = toSignal(inject(ActivatedRoute).queryParamMap, {
    requireSync: true,
  });

  protected readonly pageSizeOptions = PAGE_SIZE_OPTIONS;
  protected readonly requests = this.store.selectSignal(selectAllRequests);
  protected readonly loading = this.store.selectSignal(selectListLoading);
  protected readonly error = this.store.selectSignal(selectListError);
  protected readonly pagination = this.store.selectSignal(selectPagination);

  protected readonly justCreated = computed(() => this.queryParams().get('created') === 'true');
  /** ngb-pagination counts pages from 1; the API counts from 0. */
  protected readonly ngbPage = computed(() => this.pagination().page + 1);

  constructor() {
    this.load(0, this.pagination().size);
  }

  protected load(page: number, size: number): void {
    this.store.dispatch(requestListPageActions.load({ page, size }));
  }

  protected changePage(ngbPage: number): void {
    this.load(ngbPage - 1, this.pagination().size);
  }

  protected changeSize(value: string): void {
    this.load(0, Number(value));
  }
}
