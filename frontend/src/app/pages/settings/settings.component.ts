import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './settings.component.html',
  styleUrl: './settings.component.scss'
})
export class SettingsComponent implements OnInit {
  company: any = { name:'', address:'', phone:'', email:'', matriculeFiscal:'', rne:'', rib:'', logoPath:'', timbreFiscal:1.000, defaultWithholdingRate:1.0 };
  users: any[] = [];
  newUser: any = { username:'', password:'', fullName:'', role:'COMMERCIAL' };
  message = '';
  error = '';

  constructor(private api: ApiService, public auth: AuthService) {}
  ngOnInit() {
    this.api.get('/settings').subscribe({ next: d => this.company = d });
    this.loadUsers();
  }

  saveCompany() {
    this.message = ''; this.error = '';
    this.api.put('/settings', this.company).subscribe({
      next: d => { this.company = d; this.message = 'Paramètres société enregistrés.'; },
      error: () => this.error = 'Erreur lors de la sauvegarde des paramètres.'
    });
  }

  loadUsers() {
    if (!this.auth.hasRole('ADMIN')) return;
    this.api.get<any[]>('/users').subscribe({ next: d => this.users = d || [], error: () => {} });
  }

  createUser() {
    this.api.post('/users', this.newUser).subscribe({
      next: () => { this.newUser = { username:'', password:'', fullName:'', role:'COMMERCIAL' }; this.loadUsers(); this.message = 'Utilisateur créé.'; },
      error: (e) => this.error = e?.error?.message || "Erreur création utilisateur (nom d'utilisateur déjà utilisé ?)."
    });
  }

  deleteUser(u: any) {
    if (!confirm(`Supprimer l'utilisateur ${u.username} ?`)) return;
    this.api.delete(`/users/${u.id}`).subscribe({ next: () => this.loadUsers() });
  }
}
