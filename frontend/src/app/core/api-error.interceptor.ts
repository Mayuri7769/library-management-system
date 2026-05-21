import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export interface ApiError {
  message: string;
  fieldErrors?: Record<string, string>;
}

export const apiErrorInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const credentials = auth.credentials();
  const request = credentials ? req.clone({ setHeaders: { Authorization: `Basic ${credentials}` } }) : req;

  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      const apiError: ApiError = {
        message: error.status === 401 ? 'Please login with valid credentials' : error.error?.message || 'Something went wrong',
        fieldErrors: error.error?.fieldErrors || {}
      };
      return throwError(() => apiError);
    })
  );
};
