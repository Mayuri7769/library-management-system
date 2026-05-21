import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

export interface ApiError {
  message: string;
  fieldErrors?: Record<string, string>;
}

export const apiErrorInterceptor: HttpInterceptorFn = (req, next) => {
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const apiError: ApiError = {
        message: error.error?.message || 'Something went wrong',
        fieldErrors: error.error?.fieldErrors || {}
      };
      return throwError(() => apiError);
    })
  );
};
