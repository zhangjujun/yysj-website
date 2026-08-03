import http from '@/utils/http'
import type { AxiosPromise } from 'axios'
import type { ApiResponse } from './home'

/**
 * 公司信息 VO（前台展示用）
 */
export interface AboutVO {
  /** 公司名称 */
  companyName: string
  /** 联系电话 */
  phone?: string
  /** 联系邮箱 */
  email?: string
  /** 公司地址 */
  address?: string
  /** Hero背景图URL */
  heroImage?: string
  /** Hero标题 */
  heroTitle?: string
  /** Hero副标题 */
  heroSubtitle?: string
  /** 公司简介 */
  intro: string
}

/**
 * 获取公司信息（公开接口）
 */
export function getAbout(): AxiosPromise<ApiResponse<AboutVO>> {
  return http.get('/api/v1/site/company') as AxiosPromise<ApiResponse<AboutVO>>
}
