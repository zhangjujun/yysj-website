import http from '@/utils/http'
import type { AxiosPromise } from 'axios'
import type { ApiResponse } from './home'

/**
 * 前台团队成员公开VO
 */
export interface SiteTeamMemberVO {
  /** 成员姓名 */
  name: string
  /** 成员职位 */
  title: string
  /** 头像URL */
  avatar?: string
}

/**
 * 获取前台团队成员列表（公开接口，不分页）
 */
export function getTeamMembers(): AxiosPromise<ApiResponse<SiteTeamMemberVO[]>> {
  return http.get('/api/v1/site/team-members') as AxiosPromise<ApiResponse<SiteTeamMemberVO[]>>
}
