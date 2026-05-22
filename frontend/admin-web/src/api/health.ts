import request from '@/utils/request'

export interface HealthVO {
  status: string
  dbTime: string
  recordId: number
}

export const getHealth = () => request.get<HealthVO>('/api/health')
