import http from '@/utils/http'
import type { AxiosPromise } from 'axios'
import type { ApiResponse } from '@/api/home'

/**
 * CMS团队成员VO（后台管理详情）
 */
export interface CmsTeamMemberVO {
  id: number
  name: string
  title: string
  avatar?: string
  createTime: string
  updateTime: string
}

/**
 * CMS分页响应
 */
export interface PageData<T> {
  records: T[]
  total: number
  size: number
  current: number
}

/**
 * 团队成员创建DTO
 */
export interface TeamMemberCreateDTO {
  name: string
  title: string
  avatar?: string
}

/**
 * 团队成员更新DTO
 */
export interface TeamMemberUpdateDTO {
  name: string
  title: string
  avatar?: string
}

/**
 * 分页查询团队成员列表
 */
export function pageTeamMembers(
  name: string | undefined,
  pageNum: number,
  pageSize: number
): AxiosPromise<ApiResponse<PageData<CmsTeamMemberVO>>> {
  return http.get('/api/v1/cms/team-members', {
    params: { name, pageNum, pageSize }
  }) as AxiosPromise<ApiResponse<PageData<CmsTeamMemberVO>>>
}

/**
 * 获取团队成员详情
 */
export function getTeamMemberDetail(
  id: number
): AxiosPromise<ApiResponse<CmsTeamMemberVO>> {
  return http.get(`/api/v1/cms/team-members/${id}`) as AxiosPromise<ApiResponse<CmsTeamMemberVO>>
}

/**
 * 新建团队成员
 */
export function createTeamMember(
  data: TeamMemberCreateDTO
): AxiosPromise<ApiResponse<CmsTeamMemberVO>> {
  return http.post('/api/v1/cms/team-members', data) as AxiosPromise<ApiResponse<CmsTeamMemberVO>>
}

/**
 * 更新团队成员
 */
export function updateTeamMember(
  id: number,
  data: TeamMemberUpdateDTO
): AxiosPromise<ApiResponse<CmsTeamMemberVO>> {
  return http.put(`/api/v1/cms/team-members/${id}`, data) as AxiosPromise<ApiResponse<CmsTeamMemberVO>>
}

/**
 * 删除团队成员
 */
export function deleteTeamMember(id: number): AxiosPromise<ApiResponse<null>> {
  return http.delete(`/api/v1/cms/team-members/${id}`) as AxiosPromise<ApiResponse<null>>
}
