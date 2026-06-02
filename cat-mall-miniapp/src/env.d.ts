/// <reference types="@dcloudio/types" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}

declare const uni: {
  navigateTo(options: { url: string }): void
  redirectTo(options: { url: string }): void
  switchTab(options: { url: string }): void
  navigateBack(options?: { delta?: number }): void
  showToast(options: { title: string; icon?: string; duration?: number }): void
  showLoading(options: { title: string; mask?: boolean }): void
  hideLoading(): void
  showModal(options: { title?: string; content: string; confirmText?: string; cancelText?: string }): Promise<{ confirm: boolean; cancel: boolean }>
  setStorageSync(key: string, value: any): void
  getStorageSync(key: string): any
  removeStorageSync(key: string): void
  getSystemInfoSync(): { [key: string]: any }
  request(options: { url: string; method?: string; data?: any; header?: any }): Promise<{ data: any; statusCode: number }>
  uploadFile(options: { url: string; filePath: string; name: string; header?: any }): Promise<{ data: string; statusCode: number }>
  $emit(event: string, ...args: any[]): void
  $on(event: string, callback: (...args: any[]) => void): void
}
