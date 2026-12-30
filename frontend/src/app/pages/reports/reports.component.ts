import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reports.component.html',
  styleUrl: './reports.component.scss'
})
export class ReportsComponent implements OnInit {
  tab: 'tva' | 'journal-ventes' | 'journal-achats' | 'recette' | 'rs' = 'tva';
  year = new Date().getFullYear();
  month = new Date().getMonth() + 1;
  start = new Date(new Date().getFullYear(), new Date().getMonth(), 1).toISOString().slice(0,10);
  end = new Date().toISOString().slice(0,10);
  day = new Date().toISOString().slice(0,10);

  tva: any = null;
  journalVentes: any[] = [];
  journalAchats: any[] = [];
  recette: any = null;

  // RS certificate
  payments: any[] = [];
  selectedPayment: any = null;
  company: any = null;

  constructor(private api: ApiService) {}
  ngOnInit() { this.loadTva(); this.api.get('/settings').subscribe({ next: d => this.company = d }); }

  loadTva() {
    this.api.get('/reports/tva', { year: this.year, month: this.month }).subscribe({ next: d => this.tva = d });
  }
  loadJournalVentes() {
    this.api.get<any[]>('/reports/journal-ventes', { start: this.start, end: this.end }).subscribe({ next: d => this.journalVentes = d || [] });
  }
  loadJournalAchats() {
    this.api.get<any[]>('/reports/journal-achats', { start: this.start, end: this.end }).subscribe({ next: d => this.journalAchats = d || [] });
  }
  loadRecette() {
    this.api.get('/reports/recette-journaliere', { date: this.day }).subscribe({ next: d => this.recette = d });
  }
  loadPaymentsForRs() {
    this.api.get<any[]>('/payments').subscribe({ next: d => {
      this.payments = (d || []).filter(p => (p.withholdingAmount && Number(p.withholdingAmount) > 0) || (p.withholdingRate && Number(p.withholdingRate) > 0) || p.partyType === 'SUPPLIER');
    }});
  }

  setTab(t: any) {
    this.tab = t;
    if (t === 'tva') this.loadTva();
    if (t === 'journal-ventes') this.loadJournalVentes();
    if (t === 'journal-achats') this.loadJournalAchats();
    if (t === 'recette') this.loadRecette();
    if (t === 'rs') this.loadPaymentsForRs();
  }

  n(v: any) { return Number(v || 0); }
  print() { window.print(); }

  exportCsv(rows: any[], filename: string) {
    if (!rows.length) return;
    const headers = Object.keys(rows[0]);
    const esc = (v: any) => `"${String(v ?? '').replace(/"/g, '""')}"`;
    const csv = [headers.join(';'), ...rows.map(r => headers.map(h => esc(r[h])).join(';'))].join('\n');
    const blob = new Blob(['\uFEFF' + csv], { type: 'text/csv;charset=utf-8;' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = filename;
    a.click();
    URL.revokeObjectURL(a.href);
  }
}
