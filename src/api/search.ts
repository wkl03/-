import request from './request'
import type { Resource, PageResult } from './resource'

export interface SearchQuery {
  keyword?: string
  page?: number
  size?: number
  ethnicGroup?: string
  categoryL1?: string
}

export const searchApi = {
  search(params: SearchQuery) {
    return request.get<any, PageResult<Resource>>('/search', { params })
  }
}
