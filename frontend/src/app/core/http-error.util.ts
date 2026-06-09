import { HttpErrorResponse } from '@angular/common/http';

interface ApiErrorBody {
  readonly message?: string;
  readonly error?: string;
}

export function getErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return 'Nao foi possivel conectar ao backend em http://localhost:8080.';
    }

    const apiError = error.error as ApiErrorBody | string | null;

    if (typeof apiError === 'string' && apiError.trim().length > 0) {
      return apiError;
    }

    if (apiError && typeof apiError === 'object') {
      if (apiError.message) {
        return apiError.message;
      }

      if (apiError.error) {
        return apiError.error;
      }
    }

    return `A API respondeu com status ${error.status}.`;
  }

  return 'Ocorreu um erro inesperado durante a chamada.';
}
