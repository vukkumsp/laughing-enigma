import { HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { Auth } from '../../services/auth/auth';
import { catchError, switchMap, throwError } from 'rxjs';


export const authInterceptorInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const authService = inject(Auth);

  const isAuthEndpoint = req.url.includes('/auth/login') || req.url.includes('/auth/refresh');
  if(req.headers.has('X-Auth-Skip') || isAuthEndpoint) {
    return next(req);
  }

  //refreshAndRetry
  const refreshAndRetry = (httpRequest: HttpRequest<unknown>, originalError: unknown) => {
    return authService.refreshAccessToken().pipe(
      switchMap(response => {
        if(!response.accessToken) {
          return throwError(() => originalError ?? new Error('No access token in refresh response'));
        }

        authService.storeAccessToken(response.accessToken);

        const newRequest = httpRequest.clone({
          setHeaders: {
            Authorization: `Bearer ${response.accessToken}`
          }
        });
        return next(newRequest);
      }),
      catchError((refreshError) => {
        authService.logout();
        router.navigate(['/login']);
        return throwError(() => refreshError);
      })
    );
  };

  const token = authService.getAccessToken();

  const authRequest = req.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`
    }
  });


  return next(authRequest).pipe(
    catchError((error) => {
      if(error.status !== 401) return throwError(() => error);
      return refreshAndRetry(req, error);
    })
  );
};
