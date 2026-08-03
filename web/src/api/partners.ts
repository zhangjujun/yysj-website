import http from '@/utils/http'
import type { AxiosPromise } from 'axios'
import type { ApiResponse } from './home'
import type { PartnerVO } from './home'

/**
 * 合作伙伴列表 API
 * 后端 SitePartnerController.list() 返回 List<SitePartnerVO>
 * 前台 PartnerVO 结构: id, name, logoUrl, website
 */
export function getPartners(): AxiosPromise<ApiResponse<PartnerVO[]>> {
  return http.get<PartnerVO[]>('/api/v1/partners') as unknown as AxiosPromise<ApiResponse<PartnerVO[]>>
}
