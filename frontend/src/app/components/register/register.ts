import { Component, inject, signal, OnInit } from "@angular/core";
import { RouterLink, Router } from "@angular/router";
import { MsalService } from "@azure/msal-angular";
import { loginRequest } from "../../auth-config";


@Component ({
    selector: 'registrar',
    standalone: true,
    imports: [RouterLink],
    templateUrl: './register.html',
    styleUrl: './register.css'
})
export class Registro implements OnInit {
    private msalService = inject(MsalService);
    private router = inject(Router);
    
    errorMensaje = signal<string | null>(null);
    isCargando = signal<boolean>(false);

    ngOnInit(): void {
        if (this.msalService.instance.getAllAccounts().length > 0) {
            this.router.navigate(['/inventario-dashboard']);
        }
    }

    onSubmit(): void {
        if (this.isCargando()) return;

        this.isCargando.set(true);
        this.errorMensaje.set(null);
        
        this.msalService.loginRedirect(loginRequest).subscribe({
            error: (err) => {
                console.error('Error al iniciar sesión con Microsoft:', err);
                this.errorMensaje.set('No se pudo iniciar sesión con Microslop. Intenta de nuevo.');
                this.isCargando.set(false);
            }
        });
    }
}