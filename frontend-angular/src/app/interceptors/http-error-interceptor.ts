import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

export interface ApiErrorPayload {
  status: number;
  message: string;
}

export const httpErrorInterceptor: HttpInterceptorFn = (req, next) => {
  return next(req).pipe(
    catchError((error: unknown) => {
      let normalized: ApiErrorPayload = {
        status: 0,
        message: 'Unexpected error while contacting the server.',
      };

      if (error instanceof HttpErrorResponse) {
        if (error.status === 0) {
          normalized = {
            status: 0,
            message: 'Cannot reach Spring Boot API. Check if the backend and CORS origin (http://localhost:4200) are configured.',
          };
        } else {
          const backendMessage =
            typeof error.error === 'string'
              ? error.error
              : error.error?.message;

          normalized = {
            status: error.status,
            message: backendMessage || `Request failed (${error.status} ${error.statusText}).`,
          };
        }
      }

      console.error('[HTTP Error]', req.method, req.urlWithParams, normalized);
      return throwError(() => normalized);
    })
  );
};