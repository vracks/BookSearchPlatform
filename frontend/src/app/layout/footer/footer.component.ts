import { Component } from '@angular/core';

@Component({
  selector: 'app-footer',
  standalone: true,
  template: `
    <footer class="app-footer">
      <p>Book Search & Discovery Platform &copy; {{ year }}</p>
    </footer>
  `,
  styles: [`
    .app-footer {
      text-align: center;
      padding: 24px;
      color: #666;
      border-top: 1px solid #eee;
      margin-top: auto;
    }
  `]
})
export class FooterComponent {
  year = new Date().getFullYear();
}
