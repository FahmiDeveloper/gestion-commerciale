import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';

type DocType = 'DEVIS' | 'BON_LIVRAISON' | 'FACTURE' | 'AVOIR';

@Component({
  selector: 'app-sales',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './sales.component.html',
  styleUrl: './sales.component.scss'
})
export class SalesComponent implements OnInit {
  activeTab: DocType = 'DEVIS';
  tabs: { key: DocType; label: string }[] = [
    { key: 'DEVIS', label: 'Devis' },
    { key: 'BON_LIVRAISON', label: 'Bons de livraison' },
    { key: 'FACTURE', label: 'Factures' },
    { key: 'AVOIR', label: 'Avoirs' },
  ];
  docs: any[] = [];
  clients: any[] = [];
  products: any[] = [];
  showForm = false;
  editing: any = null;
  form: any = this.emptyDoc();
  viewing: any = null;
  company: any = null;
  error = '';

  constructor(private api: ApiService) {}
  ngOnInit() { this.load(); this.loadRefs(); this.api.get('/settings').subscribe({ next: d => this.company = d }); }

  load() { this.api.get<any[]>('/sales', { type: this.activeTab }).subscribe({ next: d => this.docs = d || [], error: () => this.error = 'Erreur de chargement.' }); }
  loadRefs() {
    this.api.get<any[]>('/clients').subscribe({ next: d => this.clients = d || [] });
    this.api.get<any[]>('/products').subscribe({ next: d => this.products = d || [] });
  }
  switchTab(t: DocType) { this.activeTab = t; this.showForm = false; this.viewing = null; this.load(); }

  emptyDoc() {
    return { type: this.activeTab, date: new Date().toISOString().slice(0,10), client: null, clientId: null, status: 'DRAFT', notes: '', withholdingRate: 0, withholdingAmount: 0, timbreFiscal: (this.activeTab === 'FACTURE' || this.activeTab === 'AVOIR') ? 1.000 : 0, lines: [this.emptyLine()] };
  }
  emptyLine() { return { product: null, description: '', quantity: 1, unitPriceHt: 0, tvaRate: 19, totalHt: 0 }; }

  openNew() { this.editing = null; this.form = this.emptyDoc(); this.form.type = this.activeTab; this.showForm = true; this.viewing = null; }
  openEdit(d: any) {
    this.editing = d;
    this.api.get<any>(`/sales/${d.id}`).subscribe({ next: full => {
      this.form = JSON.parse(JSON.stringify(full));
      if (this.form.date) this.form.date = this.form.date.toString().slice(0,10);
      if (!this.form.client) this.form.client = null;
      if (!this.form.lines?.length) this.form.lines = [this.emptyLine()];
      this.showForm = true; this.viewing = null;
    }});
  }

  compareId = (a: any, b: any) => a && b ? a.id === b.id : a === b;

  addLine() { this.form.lines.push(this.emptyLine()); }
  removeLine(i: number) { this.form.lines.splice(i, 1); if (!this.form.lines.length) this.addLine(); this.recalc(); }

  onProductChange(line: any) {
    const p = this.products.find(x => x.id == line.product?.id || x.id == line.product);
    if (p) {
      line.product = { id: p.id };
      if (!line.description) line.description = p.designation;
      line.unitPriceHt = Number(p.salePriceHt || 0);
      line.tvaRate = Number(p.tvaRate || 0);
      line.description = p.designation;
    }
    this.recalc();
  }

  recalc() {
    let ht = 0, tva = 0;
    for (const l of this.form.lines) {
      const q = Number(l.quantity || 0); const pu = Number(l.unitPriceHt || 0); const rate = Number(l.tvaRate || 0);
      l.totalHt = +(q * pu).toFixed(3);
      ht += l.totalHt;
      tva += +(l.totalHt * rate / 100).toFixed(3);
    }
    this.form.totalHt = +ht.toFixed(3);
    this.form.totalTva = +tva.toFixed(3);
    const timbre = Number(this.form.timbreFiscal || 0);
    this.form.totalTtc = +(ht + tva + timbre).toFixed(3);
    const rsRate = Number(this.form.withholdingRate || 0);
    if (rsRate > 0) this.form.withholdingAmount = +((ht + tva) * rsRate / 100).toFixed(3);
    else this.form.withholdingAmount = Number(this.form.withholdingAmount || 0);
    this.form.netToPay = +(this.form.totalTtc - Number(this.form.withholdingAmount || 0)).toFixed(3);
  }

  save() {
    this.recalc();
    const payload = JSON.parse(JSON.stringify(this.form));
    payload.type = this.activeTab;
    if (payload.client && payload.client.id) payload.client = { id: payload.client.id }; else payload.client = null;
    payload.lines = payload.lines.map((l: any) => ({
      ...l,
      product: l.product && (l.product.id || l.product) ? { id: Number(l.product.id || l.product) } : null
    }));
    const req = this.editing ? this.api.put(`/sales/${this.editing.id}`, payload) : this.api.post('/sales', payload);
    req.subscribe({ next: () => { this.showForm = false; this.load(); }, error: (e) => alert(e?.error?.message || 'Erreur lors de la sauvegarde.') });
  }

  validate(d: any) { if (!confirm('Valider ce document ? Cette action mettra à jour le stock.')) return; this.api.post(`/sales/${d.id}/validate`, {}).subscribe({ next: () => this.load(), error: (e) => alert('Erreur validation.') }); }
  convert(d: any, target: string) { if (!confirm(`Convertir en ${target} ?`)) return; this.api.post(`/sales/${d.id}/convert?targetType=${target}`, {}).subscribe({ next: () => { this.switchTab(target as DocType); }, error: () => alert('Erreur conversion.') }); }
  remove(d: any) { if (!confirm(`Supprimer ${d.number || 'ce document'} ?`)) return; this.api.delete(`/sales/${d.id}`).subscribe({ next: () => this.load(), error: () => alert('Suppression impossible.') }); }

  view(d: any) { this.api.get<any>(`/sales/${d.id}`).subscribe({ next: full => { this.viewing = full; this.showForm = false; } }); }
  print() { window.print(); }

  n(v: any) { return Number(v || 0); }
  labelType(t: string) { return ({DEVIS:'Devis', BON_LIVRAISON:'Bon de Livraison', FACTURE:'Facture', AVOIR:'Avoir'} as any)[t] || t; }
}

