import request from './request'

export interface Resource {
  id: number
  title: string
  ethnicGroup: string
  categoryL1: string
  categoryL2: string
  contentType: string
  content: string
  mediaUrl: string
  sourceName: string
  sourceUrl: string
  license: string
  copyrightNote: string
  summary: string
  reviewedStatus: string
  createdAt: string
  updatedAt: string
}

export interface PageResult<T> {
  total: number
  records: T[]
  page: number
  size: number
  pages: number
}

export interface ResourceQuery {
  page?: number
  size?: number
  ethnicGroup?: string
  categoryL1?: string
  contentType?: string
}

export const resourceApi = {
  list(params: ResourceQuery) {
    return request.get<any, PageResult<Resource>>('/resources', { params })
  },
  
  getById(id: number) {
    return request.get<any, Resource>(`/resources/${id}`)
  },
  
  create(data: Partial<Resource>) {
    return request.post<any, Resource>('/resources', data)
  },
  
  update(id: number, data: Partial<Resource>) {
    return request.put<any, any>(`/resources/${id}`, data)
  },
  
  review(id: number, status: 'APPROVED' | 'REJECTED') {
    return request.post<any, any>(`/resources/${id}/review`, null, { params: { status } })
  },
  
  delete(id: number) {
    return request.delete<any, any>(`/resources/${id}`)
  },
  
  getSummary(id: number) {
    return request.get<any, any>(`/resources/${id}/summary`)
  }
}
