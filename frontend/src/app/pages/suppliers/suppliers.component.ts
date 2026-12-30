import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-suppliers',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './suppliers.component.html',
  styleUrl: './suppliers.component.scss'
})
export class SuppliersComponent implements OnInit {
  suppliers: any[] = []; filtered: any[] = []; q = '';
  showForm = false; editing: any = null;
  form: any = { name: '', matriculeFiscal: '', address: '', phone: '', email: '', rib: '', paymentTerms: '', active: true };
  constructor(private api: ApiService) {}
  ngOnInit() { this.load(); }
  load() { this.api.get<any[]>('/suppliers').subscribe({ next: d => { this.suppliers = d || []; this.apply(); } }); }
  apply() { const q = this.q.toLowerCase(); this.filtered = this.suppliers.filter(s => !q || [s.name,s.matriculeFiscal,s.phone,s.email].some(v => (v||'').toLowerCase().includes(q))); }
  openNew() { this.editing = null; this.form = { name: '', matriculeFiscal: '', address: '', phone: '', email: '', rib: '', paymentTerms: '', active: true }; this.showForm = true; }
  openEdit(s: any) { this.editing = s; this.form = { ...s }; this.showForm = true; }
  save() { const req = this.editing ? this.api.put(`/suppliers/${this.editing.id}`, this.form) : this.api.post('/suppliers', this.form); req.subscribe({ next: () => { this.showForm = false; this.load(); }, error: () => alert('Erreur sauvegarde fournisseur.') }); }
  remove(s: any) { if (!confirm(`Supprimer le fournisseur "${s.name}" ?`)) return; this.api.delete(`/suppliers/${s.id}`).subscribe({ next: () => this.load(), error: () => alert('Suppression impossible.') }); }
}
