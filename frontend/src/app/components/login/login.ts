import { Component, inject, signal, OnInit, OnDestroy } from "@angular/core";
import { RouterLink, Router } from "@angular/router";
import { MsalService, MsalBroadcastService } from "@azure/msal-angular";
import { InteractionStatus } from "@azure/msal-browser";
import { filter, Subject, takeUntil } from "rxjs";
import { loginRequest } from "../../auth-config"; 

@Component ({
    selector: 'login',
    standalone: true,
    imports: [RouterLink],
    templateUrl: './login.html',
    styleUrl: './login.css'
})
export class Login implements OnInit, OnDestroy {
    private msalService = inject(MsalService);
    private msalBroadcastService = inject(MsalBroadcastService);
    private router = inject(Router);
    private destroy$ = new Subject<void>();
    
    errorMensaje = signal<string | null>(null);
    isCargando = signal<boolean>(false);

    ngOnInit(): void {
        if (this.msalService.instance.getAllAccounts().length > 0) {
            this.router.navigate(['/inventario-dashboard']);
        }
    }

    ngOnDestroy(): void {
        this.destroy$.next();
        this.destroy$.complete();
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