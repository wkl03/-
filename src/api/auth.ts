import request from './request'

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  expiresIn: number
  user: {
    id: number
    username: string
    role: string
  }
}

export const authApi = {
  login(data: LoginRequest) {
    return request.post<any, any>('/auth/login', data)
  },
  
  getCurrentUser() {
    return request.get<any, any>('/auth/me')
  },
  
  logout() {
    return request.post<any, any>('/auth/logout')
  }
}
