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

export function inferCategoryIcon(name?: string): CategoryIconKey {
  const text = String(name || '').toLowerCase()
  if (text.includes('云') || text.includes('服务器') || text.includes('资源') || text.includes('存储') || text.includes('cloud')) return 'cloud'
  if (text.includes('影音') || text.includes('视频') || text.includes('音乐') || text.includes('媒体') || text.includes('娱乐')) return 'media'
  if (text.includes('ai') || text.includes('智能') || text.includes('模型')) return 'ai'
  if (text.includes('办公') || text.includes('效率') || text.includes('设计') || text.includes('工具')) return 'work'
  if (text.includes('学习') || text.includes('教育') || text.includes('课程')) return 'book'
  if (text.includes('生活') || text.includes('房租') || text.includes('水电') || text.includes('账单')) return 'home'
  if (text.includes('域名') || text.includes('domain')) return 'domain'
  if (text.includes('网盘') || text.includes('备份') || text.includes('硬盘')) return 'storage'
  return 'grid'
}

export function categoryIconLabel(icon?: string) {
  const key = normalizeCategoryIcon(icon)
  return categoryIconOptions.find((item) => item.key === key)?.label || '类'
}

export function categoryIconColor(icon?: string, fallback?: string) {
  return fallback || categoryIconOptions.find((item) => item.key === normalizeCategoryIcon(icon))?.color || '#009f95'
}
