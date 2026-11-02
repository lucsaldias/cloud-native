import { ApplicationConfig, APP_INITIALIZER, inject, provideAppInitializer } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { 
    MSAL_INSTANCE, 
    MSAL_GUARD_CONFIG, 
    MsalService, 
    MsalGuard, 
    MsalBroadcastService 
} from '@azure/msal-angular';
import { PublicClientApplication } from '@azure/msal-browser';
import { msalConfig, MsalGuardConfigFactory } from './auth-config';
import { firstValueFrom } from 'rxjs';
import { authInterceptor } from './auth.interceptor';

function MSALInstanceFactory(): PublicClientApplication {
    return new PublicClientApplication(msalConfig);
}

export const appConfig: ApplicationConfig = {
    providers: [
        provideRouter(routes),
        provideHttpClient(withInterceptors([authInterceptor])),
        {
            provide: MSAL_INSTANCE,
            useFactory: MSALInstanceFactory
        },
        {
            provide: MSAL_GUARD_CONFIG,
            useFactory: MsalGuardConfigFactory
        },
        MsalService,
        MsalGuard,
        MsalBroadcastService,

        provideAppInitializer(async () => {
          inject(MsalBroadcastService);
          const msal = inject(MsalService);

          try {
            await firstValueFrom(
              msal.handleRedirectObservable({ navigateToLoginRequestUrl: false })
            );
          } catch (error) {
            console.error('Error al procesar el retorno de Microsoft:', error);
          }

          const cuentas = msal.instance.getAllAccounts();
          if (cuentas.length > 0) {
            msal.instance.setActiveAccount(cuentas[0]);
            localStorage.setItem('currentUser', cuentas[0].name ?? cuentas[0].username);
          }
        })
    ]
};