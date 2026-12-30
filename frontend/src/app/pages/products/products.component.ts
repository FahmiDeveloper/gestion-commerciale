import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './products.component.html',
  styleUrl: './products.component.scss'
})
export class ProductsComponent implements OnInit {
  products: any[] = [];
  filtered: any[] = [];
  q = '';
  showLowOnly = false;
  showForm = false;
  editing: any = null;
  form: any = this.empty();
  movements: any[] = [];
  showMovements = false;
  movementProduct: any = null;
  adjustId: number | null = null;
  adjustQty: number = 0;
  adjustReason = 'INVENTAIRE';
  error = '';

  constructor(private api: ApiService) {}
  ngOnInit() { this.load(); }

  empty() {
    return { reference: '', designation: '', barcode: '', family: '', unit: 'PCS', purchasePriceHt: 0, salePriceHt: 0, tvaRate: 19, stockQuantity: 0, minStock: 0, active: true };
  }

  load() {
    this.api.get<any[]>('/products').subscribe({
      next: d => { this.products = d || []; this.applyFilter(); },
      error: () => this.error = 'Erreur de chargement des articles.'
    });
  }

  applyFilter() {
    const q = this.q.toLowerCase().trim();
    this.filtered = this.products.filter(p => {
      const matchQ = !q || [p.reference, p.designation, p.barcode, p.family].some(v => (v || '').toLowerCase().includes(q));
      const matchLow = !this.showLowOnly || (Number(p.stockQuantity) <= Number(p.minStock));
      return matchQ && matchLow;
    });
  }

  openNew() { this.editing = null; this.form = this.empty(); this.showForm = true; }
  openEdit(p: any) { this.editing = p; this.form = { ...p }; this.showForm = true; }
  cancel() { this.showForm = false; this.editing = null; }

  save() {
    const req = this.editing ? this.api.put(`/products/${this.editing.id}`, this.form) : this.api.post('/products', this.form);
    req.subscribe({ next: () => { this.showForm = false; this.load(); }, error: (e) => alert(e?.error?.message || 'Erreur lors de la sauvegarde.') });
  }

  remove(p: any) {
    if (!confirm(`Supprimer l'article "${p.designation}" ?`)) return;
    this.api.delete(`/products/${p.id}`).subscribe({ next: () => this.load(), error: () => alert('Suppression impossible (article utilisé).') });
  }

  openMovements(p: any) {
    this.movementProduct = p;
    this.showMovements = true;
    this.api.get<any[]>('/products/movements', { productId: p.id }).subscribe({ next: d => this.movements = d || [] });
  }

  openAdjust(p: any) { this.adjustId = p.id; this.adjustQty = Number(p.stockQuantity); this.adjustReason = 'INVENTAIRE'; }
  submitAdjust() {
    if (this.adjustId == null) return;
    this.api.post(`/products/${this.adjustId}/adjust`, { newQuantity: this.adjustQty, reason: this.adjustReason }).subscribe({
      next: () => { this.adjustId = null; this.load(); if (this.movementProduct) this.openMovements(this.movementProduct); },
      error: () => alert('Erreur lors de l\'ajustement.')
    });
  }

  n(v: any) { return Number(v || 0); }
}
