import http from '@/utils/http'
import type { AxiosPromise } from 'axios'

export interface ApiResponse<T = unknown> {
  code: number
  msg: string
  data: T
}

export interface WorkImageVO {
  id: number
  portfolioId: number
  imageUrl: string
  imageThumb: string
  sort: number
}

export interface WorkDetailVO {
  id: number
  title: string
  category: string
  categoryLabel: string
  coverImage: string
  coverImageMedium: string
  brief?: string
  description?: string
  publishTime: string
  viewCount: number
  images: WorkImageVO[]
}

export interface WorkRelatedVO {
  id: number
  title: string
  category: string
  categoryLabel: string
  coverThumb: string
  brief?: string
}

export function getWorkDetail(id: number): AxiosPromise<ApiResponse<WorkDetailVO>> {
  return http.get<WorkDetailVO>(`/api/v1/site/portfolio/${id}`) as unknown as AxiosPromise<ApiResponse<WorkDetailVO>>
}

export function getWorkRelated(id: number): AxiosPromise<ApiResponse<WorkRelatedVO[]>> {
  return http.get<WorkRelatedVO[]>(`/api/v1/site/portfolio/${id}/related`) as unknown as AxiosPromise<ApiResponse<WorkRelatedVO[]>>
}
