import { useHead } from '@vueuse/head'

export interface SeoMeta {
  title: string
  description?: string
  keywords?: string
  canonicalUrl?: string
  ogImage?: string
  ogType?: string
  jsonLd?: Record<string, unknown>
}

/**
 * 注入页面 SEO meta 标签
 * 使用 @vueuse/head 在客户端动态注入 title/meta/og/canonical/JSON-LD
 */
export function useSeoMeta(meta: SeoMeta) {
  const brandSuffix = ' - 印象品牌'
  const fullTitle = meta.title.includes(brandSuffix)
    ? meta.title
    : meta.title + brandSuffix

  const headData: Record<string, unknown> = {
    title: fullTitle,
    meta: [
      { name: 'description', content: meta.description || meta.title },
      { name: 'keywords', content: meta.keywords || '品牌设计,视觉设计' },
    ],
  }

  if (meta.canonicalUrl) {
    headData.link = [
      { rel: 'canonical', href: meta.canonicalUrl },
    ]
  }

  if (meta.ogImage) {
    const ogMetas = [
      { property: 'og:title', content: fullTitle },
      { property: 'og:description', content: meta.description || meta.title },
      { property: 'og:image', content: meta.ogImage },
      { property: 'og:url', content: meta.canonicalUrl || window.location.href },
      { property: 'og:type', content: meta.ogType || 'website' },
      { name: 'twitter:card', content: 'summary_large_image' },
      { name: 'twitter:title', content: fullTitle },
      { name: 'twitter:description', content: meta.description || meta.title },
      { name: 'twitter:image', content: meta.ogImage },
    ]
    if (!headData.meta) headData.meta = []
    ;(headData.meta as Record<string, unknown>[]).push(...ogMetas)
  }

  if (meta.jsonLd) {
    headData.script = [
      {
        type: 'application/ld+json',
        children: JSON.stringify(meta.jsonLd),
      },
    ]
  }

  useHead(headData)
}
