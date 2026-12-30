import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-payments',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './payments.component.html',
  styleUrl: './payments.component.scss'
})
export class PaymentsComponent implements OnInit {
  payments: any[] = [];
  clients: any[] = [];
  suppliers: any[] = [];
  showForm = false;
  form: any = this.empty();
  filterStart = '';
  filterEnd = '';
  partyFilter: 'ALL' | 'CLIENT' | 'SUPPLIER' = 'ALL';

  constructor(private api: ApiService) {}
  ngOnInit() { this.load(); this.api.get<any[]>('/clients').subscribe({ next: d => this.clients = d||[] }); this.api.get<any[]>('/suppliers').subscribe({ next: d => this.suppliers = d||[] }); }

  load() {
    const params: any = {};
    if (this.filterStart && this.filterEnd) {
      this.api.get<any[]>('/payments/by-date', { start: this.filterStart, end: this.filterEnd }).subscribe({ next: d => { this.payments = this.applyPartyFilter(d||[]); } });
    } else {
      this.api.get<any[]>('/payments').subscribe({ next: d => { this.payments = this.applyPartyFilter(d||[]); } });
    }
  }
  applyPartyFilter(list: any[]) { return list.filter(p => this.partyFilter === 'ALL' || p.partyType === this.partyFilter).sort((a,b)=> (b.date||'').localeCompare(a.date||'')); }

  empty() { return { date: new Date().toISOString().slice(0,10), method: 'ESPECES', amount: 0, partyType: 'CLIENT', client: null, supplier: null, reference: '', notes: '', status: 'RECU', withholdingRate: 0, withholdingAmount: 0 }; }
  openNew() { this.form = this.empty(); this.showForm = true; }

  save() {
    const payload = { ...this.form };
    if (payload.partyType === 'CLIENT') { payload.supplier = null; payload.client = payload.client?.id ? { id: payload.client.id } : null; }
    else { payload.client = null; payload.supplier = payload.supplier?.id ? { id: payload.supplier.id } : null; }
    this.api.post('/payments', payload).subscribe({
      next: () => { this.showForm = false; this.load(); },
      error: () => alert('Erreur lors de l enregistrement du paiement.')
    });
  }

  remove(p: any) { if (!confirm('Supprimer ce paiement ?')) return; this.api.delete(`/payments/${p.id}`).subscribe({ next: () => this.load() }); }
  n(v: any) { return Number(v||0); }
}
