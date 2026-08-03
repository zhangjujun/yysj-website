import http from '@/utils/http'

export interface ContactForm {
  name: string
  email: string
  message?: string
}

export interface ApiResponse<T = unknown> {
  code: number
  msg: string
  data: T
}

export function submitContact(form: ContactForm): Promise<ApiResponse<null>> {
  return http.post<ApiResponse<null>>('/v1/contact', form) as unknown as Promise<ApiResponse<null>>
}

export function getCompanyInfo(): Promise<ApiResponse<{
  companyName: string
  phone: string
  email: string
  address: string
}>> {
  return http.get<ApiResponse<{
    companyName: string
    phone: string
    email: string
    address: string
  }>>('/v1/site/company') as unknown as Promise<ApiResponse<{
    companyName: string
    phone: string
    email: string
    address: string
  }>>
}
