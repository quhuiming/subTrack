export type CategoryIconKey = 'cloud' | 'domain' | 'ai' | 'storage' | 'media' | 'work' | 'book' | 'home' | 'grid'

export const categoryIconOptions: Array<{ key: CategoryIconKey; label: string; color: string }> = [
  { key: 'cloud', label: '云资源', color: '#1677ff' },
  { key: 'domain', label: '域名网络', color: '#12b76a' },
  { key: 'ai', label: 'AI 工具', color: '#7657ff' },
  { key: 'storage', label: '存储备份', color: '#1271e8' },
  { key: 'media', label: '影音娱乐', color: '#ff7a1a' },
  { key: 'work', label: '办公效率', color: '#475467' },
  { key: 'book', label: '学习教育', color: '#12b76a' },
  { key: 'home', label: '生活账单', color: '#ff8a1f' },
  { key: 'grid', label: '通用分类', color: '#009f95' }
]

const aliasMap: Record<string, CategoryIconKey> = {
  play: 'media',
  video: 'media',
  music: 'media',
  briefcase: 'work',
  tool: 'work',
  drive: 'storage',
  disk: 'storage'
}

export function normalizeCategoryIcon(icon?: string): CategoryIconKey {
  const key = String(icon || '').trim().toLowerCase()
  if (categoryIconOptions.some((item) => item.key === key)) return key as CategoryIconKey
  return aliasMap[key] || 'grid'
}

export function categoryIconLabel(icon?: string) {
  const key = normalizeCategoryIcon(icon)
  return categoryIconOptions.find((item) => item.key === key)?.label || '类'
}

export function categoryIconColor(icon?: string, fallback?: string) {
  return fallback || categoryIconOptions.find((item) => item.key === normalizeCategoryIcon(icon))?.color || '#009f95'
}
