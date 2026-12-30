import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-clients',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './clients.component.html',
  styleUrl: './clients.component.scss'
})
export class ClientsComponent implements OnInit {
  clients: any[] = []; filtered: any[] = []; q = '';
  showForm = false; editing: any = null;
  form: any = { name: '', type: 'PROFESSIONNEL', matriculeFiscal: '', address: '', phone: '', email: '', creditLimit: 0, active: true };
  fiche: any = null; showFiche = false;
  constructor(private api: ApiService) {}
  ngOnInit() { this.load(); }
  load() { this.api.get<any[]>('/clients').subscribe({ next: d => { this.clients = d || []; this.apply(); } }); }
  apply() { const q = this.q.toLowerCase(); this.filtered = this.clients.filter(c => !q || [c.name,c.matriculeFiscal,c.phone,c.email].some(v => (v||'').toLowerCase().includes(q))); }
  openNew() { this.editing = null; this.form = { name: '', type: 'PROFESSIONNEL', matriculeFiscal: '', address: '', phone: '', email: '', creditLimit: 0, active: true }; this.showForm = true; }
  openEdit(c: any) { this.editing = c; this.form = { ...c }; this.showForm = true; }
  save() { const req = this.editing ? this.api.put(`/clients/${this.editing.id}`, this.form) : this.api.post('/clients', this.form); req.subscribe({ next: () => { this.showForm = false; this.load(); }, error: () => alert('Erreur sauvegarde client.') }); }
  remove(c: any) { if (!confirm(`Supprimer le client "${c.name}" ?`)) return; this.api.delete(`/clients/${c.id}`).subscribe({ next: () => this.load(), error: () => alert('Suppression impossible.') }); }
  openFiche(c: any) { this.api.get(`/clients/${c.id}/fiche`).subscribe({ next: d => { this.fiche = d; this.showFiche = true; } }); }
  n(v: any) { return Number(v || 0); }
  printFiche() { window.print(); }
}
