import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  stats: any = null;
  lowStock: any[] = [];
  recentSales: any[] = [];
  loading = true;
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit() { this.load(); }

  load() {
    this.loading = true;
    this.error = '';
    this.api.get('/reports/dashboard').subscribe({
      next: (s) => { this.stats = s; this.loading = false; },
      error: () => { this.error = 'Impossible de charger le tableau de bord. Vérifiez que le backend est démarré.'; this.loading = false; }
    });
    this.api.get<any[]>('/products/low-stock').subscribe({ next: d => this.lowStock = d, error: () => {} });
    this.api.get<any[]>('/sales', { type: 'FACTURE' }).subscribe({ next: d => this.recentSales = (d || []).slice(0, 8), error: () => {} });
  }

  n(v: any): number { return v ? Number(v) : 0; }
}
