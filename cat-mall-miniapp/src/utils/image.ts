const IMG_BASE = 'http://172.92.9.252:8080'

export function getImageUrl(path: string): string {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  return IMG_BASE + path
}
