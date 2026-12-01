import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';

import { AuthStorage } from '../auth/auth-storage';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive, TranslatePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './navbar.component.html',
})
export class NavbarComponent {
  private readonly storage = inject(AuthStorage);
  private readonly router = inject(Router);

  protected readonly isAuthenticated = this.storage.isAuthenticated;

  protected logout(): void {
    this.storage.clear();
    void this.router.navigate(['/login']);
  }
}
