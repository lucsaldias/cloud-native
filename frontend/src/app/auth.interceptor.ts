import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { MsalService } from '@azure/msal-angular';
import { catchError, of, switchMap } from 'rxjs';
import { apiScope } from './auth-config';
 
const API_URL = 'http://localhost:8080';
 
export const authInterceptor: HttpInterceptorFn = (req, next) => {
    const msal = inject(MsalService);
    const account = msal.instance.getActiveAccount() ?? msal.instance.getAllAccounts()[0];
 
    if (!account || !req.url.startsWith(API_URL)) {
        return next(req);
    }
 
    return msal.acquireTokenSilent({ scopes: [apiScope], account }).pipe(
        catchError(() => of(null)),
        switchMap(result =>
            next(
                result
                    ? req.clone({ setHeaders: { Authorization: `Bearer ${result.accessToken}` } })
                    : req
            )
        )
    );
};