export const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api'

export const QUERY_KEYS = {
  players: ['players'] as const,
  player: (id: number) => ['players', id] as const,
  modelStatus: ['model', 'status'] as const,
} as const
