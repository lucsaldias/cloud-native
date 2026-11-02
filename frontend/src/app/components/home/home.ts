import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { MsalService } from '@azure/msal-angular';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class HomeComponent implements OnInit {
  private router = inject(Router);
  private msalService = inject(MsalService);

  ngOnInit(): void {
    if (this.msalService.instance.getAllAccounts().length > 0) {
      this.router.navigate(['inventario-dashboard']);
    }
  }

  entrarComoInvitado(){
    localStorage.setItem('currentUser', 'Invitado');
    this.router.navigate(['/inventario-dashboard']);
  }
}