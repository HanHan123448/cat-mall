interface RequestOptions {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  params?: Record<string, any>
  header?: Record<string, string>
  showLoading?: boolean
}

interface ApiResponse<T = any> {
  code: number
  msg: string
  data: T
}

// 微信开发者工具中 localhost 可能无法访问，使用本机 IP
// 如果还是连不上，打开终端运行 ipconfig，把下面 IP 换成你的 IPv4 地址
const BASE_URL = 'https://6837eed9.r37.cpolar.top/api'

function buildQueryString(params: Record<string, any>): string {
  const parts: string[] = []
  for (const key of Object.keys(params)) {
    const val = params[key]
    if (val === undefined || val === null || val === '') continue
    parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(val))
  }
  return parts.length ? '?' + parts.join('&') : ''
}

function getToken(): string {
  try {
    return uni.getStorageSync('token') || ''
  } catch {
    return ''
  }
}

export async function request<T = any>(options: RequestOptions): Promise<T> {
  const { url, method = 'GET', data, params, header = {}, showLoading = false } = options

  const token = getToken()
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...header
  }
  if (token) {
    headers['Authorization'] = token
  }

  const fullUrl = params ? BASE_URL + url + buildQueryString(params) : BASE_URL + url

  if (showLoading) {
    uni.showLoading({ title: '加载中...', mask: true })
  }

  try {
    const res = await uni.request({
      url: fullUrl,
      method,
      data,
      header: headers
    })

    if (showLoading) uni.hideLoading()

    const apiRes = res.data as ApiResponse<T>

    if (apiRes.code === 200) {
      return apiRes.data
    }

    if (apiRes.code === 401) {
      try { uni.removeStorageSync('token') } catch {}
      uni.showToast({ title: '请先登录', icon: 'none' })
      setTimeout(() => {
        uni.navigateTo({ url: '/pages/login/login' })
      }, 1000)
      throw new Error(apiRes.msg || '未授权')
    }

    throw new Error(apiRes.msg || '请求失败')
  } catch (err: any) {
    if (showLoading) uni.hideLoading()
    if (err.message && err.message !== '请求失败') {
      throw err
    }
    const msg = err.message || '网络错误'
    uni.showToast({ title: msg, icon: 'none' })
    throw err
  }
}
