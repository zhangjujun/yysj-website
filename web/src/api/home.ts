import http from '@/utils/http'
import type { AxiosPromise } from 'axios'

export interface ApiResponse<T = unknown> {
  code: number
  msg: string
  data: T
}

export interface HeroVO {
  title: string
  subtitle: string
  image: string
}

export interface FeaturedWorkVO {
  id: number
  title: string
  category: string
  categoryLabel: string
  coverThumb: string
  coverMedium: string
  brief?: string
}

export interface PartnerVO {
  id: number
  name: string
  logoUrl: string
  website?: string
}

export interface SiteHomeVO {
  hero: HeroVO
  featuredWorks: FeaturedWorkVO[]
  partners: PartnerVO[]
}

export function getHomeData(): AxiosPromise<ApiResponse<SiteHomeVO>> {
  return http.get<SiteHomeVO>('/api/v1/site/home') as unknown as AxiosPromise<ApiResponse<SiteHomeVO>>
}
