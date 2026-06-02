import axios, { AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

export interface ApiResponse<T = any> {
  code: number
  msg: string
  data: T
}

const http = axios.create({
  baseURL: '/api',
  timeout: 30000
})

http.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = localStorage.getItem('admin_token')
    if (token && config.headers) {
      config.headers['Authorization'] = token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

http.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data as ApiResponse
    if (res.code === 401) {
      localStorage.removeItem('admin_token')
      ElMessage.error('登录已过期，请重新登录')
      router.push({ name: 'Login' })
      return Promise.reject(new Error(res.msg || '登录已过期'))
    }
    if (res.code !== 200) {
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res as any
  },
  (error) => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

// Wrap to return ApiResponse<T> instead of AxiosResponse
const request = {
  get<T = any>(url: string, config?: any): Promise<ApiResponse<T>> {
    return http.get(url, config) as any
  },
  post<T = any>(url: string, data?: any, config?: any): Promise<ApiResponse<T>> {
    return http.post(url, data, config) as any
  },
  put<T = any>(url: string, data?: any, config?: any): Promise<ApiResponse<T>> {
    return http.put(url, data, config) as any
  },
  delete<T = any>(url: string, config?: any): Promise<ApiResponse<T>> {
    return http.delete(url, config) as any
  }
}

export default request
