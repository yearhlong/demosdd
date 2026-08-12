import axios from 'axios';

const STORAGE_KEY = 'gov-bl-basic-auth';

export function setBasicAuth(username: string, password: string) {
  const token = btoa(`${username}:${password}`);
  localStorage.setItem(STORAGE_KEY, token);
}

export function clearBasicAuth() {
  localStorage.removeItem(STORAGE_KEY);
}

export function getStoredAuthHeader(): string | null {
  const token = localStorage.getItem(STORAGE_KEY);
  return token ? `Basic ${token}` : null;
}

const httpClient = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

httpClient.interceptors.request.use((config) => {
  const auth = getStoredAuthHeader();
  if (auth) {
    config.headers.Authorization = auth;
  }
  return config;
});

export default httpClient;
