export interface PlayerPerformance {
  id?: number
  playerName: string
  age: number
  position: string
  goals: number
  assists: number
  matchesPlayed: number
  minutesPlayed: number
  performanceScore: number
  label: number
}

export interface PlayerMetrics {
  age: number
  goals: number
  assists: number
  matchesPlayed: number
  minutesPlayed: number
  performanceScore: number
}

export interface ModelStatus {
  lastTrained: string
  datasetSize: number
  isTraining: boolean
}

export interface PredictionResult {
  prediction: boolean
  confidence: number
  featureImportance: Record<string, number>
  modelVersion: string
  processingTime: number
}

export interface ModelVersion {
  version: string
  timestamp: string
  accuracy: number
  hyperparameters: Record<string, any>
  filePath: string
}

export interface ModelMetrics {
  accuracy: number
  precision: number
  recall: number
  f1Score: number
  totalPredictions: number
  featureWeights: Record<string, number>
  lastTrained: string
  datasetSize: number
}

export interface Analytics {
  totalPlayers: number
  avgAge: number
  avgGoals: number
  avgAssists: number
  avgPerformanceScore: number
  playerClusters: Array<{
    clusterId: number
    count: number
    avgPerformance: number
  }>
  careerTrajectories: Array<{
    age: number
    avgPerformance: number
  }>
}

export interface ApiResponse<T> {
  data: T
  message?: string
}
