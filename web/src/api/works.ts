import http from '@/utils/http'
import type { AxiosPromise } from 'axios'
import { FeaturedWorkVO } from './home'

export interface ApiResponse<T = unknown> {
  code: number
  msg: string
  data: T
}

export interface PageData<T> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
  hasMore: boolean
}

export interface WorksListParams {
  category?: '' | 'album' | 'rollup'
  pageNum?: number
  pageSize?: number
}

/**
 * 作品列表 API
 * 后端 PortfolioCardVO 字段: id, title, category, categoryLabel, coverThumb, brief
 * 与前台 FeaturedWorkVO 结构一致
 */
export function getWorksList(
  params: WorksListParams
): AxiosPromise<ApiResponse<PageData<FeaturedWorkVO>>> {
  return http.get<PageData<FeaturedWorkVO>>('/api/v1/portfolio', { params }) as unknown as AxiosPromise<
    ApiResponse<PageData<FeaturedWorkVO>>
  >
}
