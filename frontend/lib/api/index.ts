import api from './client'
import type { PlayerPerformance, PlayerMetrics, ModelStatus, PredictionResult, ModelVersion, ModelMetrics, Analytics } from '@/types'

export const performanceApi = {
  getAll: () => api.get<PlayerPerformance[]>('/performances'),
  create: (data: Omit<PlayerPerformance, 'id'>) => api.post<PlayerPerformance>('/performances', data),
  update: (id: number, data: Omit<PlayerPerformance, 'id'>) => api.put<PlayerPerformance>(`/performances/${id}`, data),
  delete: (id: number) => api.delete(`/performances/${id}`),
}

export const predictionApi = {
  predict: (metrics: PlayerMetrics) => api.post<boolean>('/performances/predict', metrics),
  predictAdvanced: (metrics: PlayerMetrics) => api.post<PredictionResult>('/performances/predict/advanced', metrics),
  predictBatch: (players: PlayerMetrics[]) => api.post<PredictionResult[]>('/performances/predict/batch', players),
}

export const modelApi = {
  retrain: () => api.post('/performances/train'),
  getStatus: () => api.get<ModelStatus>('/performances/model/status'),
  getMetrics: () => api.get<ModelMetrics>('/performances/model/metrics'),
  getVersions: () => api.get<ModelVersion[]>('/performances/model/versions'),
  saveVersion: (version: string) => api.post(`/performances/model/version/${version}`),
  loadVersion: (version: string) => api.post(`/performances/model/version/${version}/load`),
  tuneHyperparameters: () => api.post<Record<string, any>>('/performances/model/tune'),
  getAnalytics: () => api.get<Analytics>('/performances/analytics'),
}
