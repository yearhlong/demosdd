import axios from 'axios';

interface ApiErrorBody {
  code?: string;
  message?: string;
}

interface ApiErrorResponse {
  success?: boolean;
  error?: ApiErrorBody;
}

export function getApiErrorMessage(error: unknown, fallback = '操作失败'): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as ApiErrorResponse | undefined;
    const message = data?.error?.message;
    if (message) {
      return message;
    }
  }
  if (error instanceof Error && !error.message.startsWith('Request failed with status code')) {
    return error.message;
  }
  return fallback;
}
