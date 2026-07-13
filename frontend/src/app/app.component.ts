import {Component, DestroyRef, inject} from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { NavbarComponent } from './shared/components/navbar/navbar.component';
import { AuthService } from './core/services/auth.service';
import {takeUntilDestroyed} from "@angular/core/rxjs-interop";

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, NavbarComponent],
  template: `
    <ng-container *ngIf="isLoggedIn; else fullPage">
      <app-navbar></app-navbar>
      <main class="main-content">
        <router-outlet></router-outlet>
      </main>
    </ng-container>
    <ng-template #fullPage>
      <router-outlet></router-outlet>
    </ng-template>
  `,
  styles: [`
    .main-content {
      padding: 24px;
      max-width: 1280px;
      margin: 0 auto;
    }
    @media (max-width: 768px) {
      .main-content { padding: 12px; }
    }
  `]
})
export class AppComponent {
  isLoggedIn = false;

  private destroyRef = inject(DestroyRef);

  constructor(private authService: AuthService) {

    this.authService.currentUser$
        .pipe(
            takeUntilDestroyed(this.destroyRef)
        )
        .subscribe(user => {
          this.isLoggedIn = !!user;
        });

  }

}
