import axios, { AxiosError, type AxiosInstance, type AxiosRequestConfig } from "axios";
import type { ApiResponse } from "@/api/types";

export const http: AxiosInstance = axios.create({
  baseURL: "/api",
  timeout: 30000
});

http.interceptors.request.use((config) => {
  const token = localStorage.getItem("cloudclinic.token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => {
    const payload = response.data as ApiResponse<unknown>;
    if (payload && payload.code === "SUCCESS") {
      response.data = payload.data;
      return response;
    }
    throw new Error(payload?.message || "请求处理失败");
  },
  (error: AxiosError<ApiResponse<unknown>>) => {
    if (error.response?.status === 401) {
      localStorage.removeItem("cloudclinic.token");
      localStorage.removeItem("cloudclinic.user");
    }
    const message = error.response?.data?.message || error.message || "网络请求失败";
    const normalized = new Error(message) as Error & { status?: number };
    normalized.status = error.response?.status;
    return Promise.reject(normalized);
  }
);

export async function get<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
  const response = await http.get<T>(url, config);
  return response.data;
}

export async function post<T>(url: string, body?: unknown, config?: AxiosRequestConfig): Promise<T> {
  const response = await http.post<T>(url, body, config);
  return response.data;
}
