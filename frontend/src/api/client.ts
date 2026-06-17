import axios, { AxiosError, type AxiosRequestConfig } from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 8000,
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('clinic.accessToken')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  config.headers['X-Trace-Id'] = crypto.randomUUID()
  if (config.method && ['post', 'put', 'patch', 'delete'].includes(config.method)) {
    config.headers['Idempotency-Key'] = crypto.randomUUID()
  }
  return config
})

export async function request<T>(config: AxiosRequestConfig, fallback: () => T | Promise<T>): Promise<T> {
  try {
    const response = await api.request(config)
    const body = response.data
    return body?.data ?? body
  } catch (error) {
    const axiosError = error as AxiosError
    if (axiosError.response && axiosError.response.status < 500) {
      throw error
    }
    return fallback()
  }
}
