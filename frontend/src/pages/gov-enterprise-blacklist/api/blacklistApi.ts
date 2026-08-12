import httpClient from '../../../api/httpClient';

export type BlacklistType = 'ARREARS_MALICIOUS' | 'COMPLAINT' | 'FRAUD' | 'OTHER';

export interface BlacklistEntry {
  id: number;
  brNumber: string;
  blacklistType: BlacklistType;
  blacklistTypeLabel: string;
  reason: string;
  remark?: string;
  status: 'ACTIVE' | 'INACTIVE';
  operator: string;
  operatedAt: string;
  version: number;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ApiResponse<T> {
  success: boolean;
  data: T;
  error?: { code: string; message: string };
}

export interface ListParams {
  page?: number;
  size?: number;
  keyword?: string;
  blacklistType?: BlacklistType;
  sort?: string;
}

export interface CreateBlacklistRequest {
  brNumber: string;
  blacklistType: BlacklistType;
  reason: string;
  remark?: string;
}

export interface UpdateBlacklistRequest {
  blacklistType: BlacklistType;
  reason: string;
  remark?: string;
  version: number;
}

export async function listBlacklistEntries(params: ListParams = {}) {
  const response = await httpClient.get<ApiResponse<PageResponse<BlacklistEntry>>>(
    '/gov-enterprise-blacklist',
    { params },
  );
  return response.data;
}

export async function createBlacklistEntry(payload: CreateBlacklistRequest) {
  const response = await httpClient.post<ApiResponse<BlacklistEntry>>(
    '/gov-enterprise-blacklist',
    payload,
  );
  return response.data;
}

export async function updateBlacklistEntry(id: number, payload: UpdateBlacklistRequest) {
  const response = await httpClient.put<ApiResponse<BlacklistEntry>>(
    `/gov-enterprise-blacklist/${id}`,
    payload,
  );
  return response.data;
}

export async function deleteBlacklistEntry(id: number) {
  const response = await httpClient.delete<ApiResponse<unknown>>(`/gov-enterprise-blacklist/${id}`);
  return response.data;
}
