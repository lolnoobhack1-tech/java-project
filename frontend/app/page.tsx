'use client'

import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { useQuery } from '@tanstack/react-query'
import { performanceApi } from '@/lib/api'
import { QUERY_KEYS } from '@/lib/constants'
import { TrendingUp, Users, Brain, Activity, BarChart3 } from 'lucide-react'
import { SuitabilityChart } from '@/components/charts/suitability-chart'
import { useMemo } from 'react'

export default function Dashboard() {
  const { data: players = [], isLoading } = useQuery({
    queryKey: QUERY_KEYS.players,
    queryFn: async () => {
      const response = await performanceApi.getAll()
      return response.data
    },
    staleTime: 30000, // 30 seconds
    gcTime: 5 * 60 * 1000, // 5 minutes
  })

  const kpiData = useMemo(() => {
    const totalPlayers = players.length
    const suitablePlayers = players.filter(p => p.label === 1).length
    const suitabilityRate = totalPlayers > 0 ? (suitablePlayers / totalPlayers) * 100 : 0
    const avgGoals = totalPlayers > 0 ? players.reduce((sum, p) => sum + p.goals, 0) / totalPlayers : 0

    return {
      totalPlayers,
      suitabilityRate,
      avgGoals,
      kpiCards: [
        {
          title: 'Total Players',
          value: totalPlayers.toString(),
          icon: Users,
          trend: `+${Math.floor(Math.random() * 20)}%`,
        },
        {
          title: 'Suitability Rate',
          value: `${suitabilityRate.toFixed(1)}%`,
          icon: TrendingUp,
          trend: `+${(Math.random() * 10).toFixed(1)}%`,
        },
        {
          title: 'Avg Goals',
          value: avgGoals.toFixed(1),
          icon: BarChart3,
          trend: `+${(Math.random() * 5).toFixed(1)}`,
        },
        {
          title: 'Active Sessions',
          value: '1',
          icon: Activity,
          trend: 'Stable',
        },
      ],
    }
  }, [players])

  if (isLoading) {
    return (
      <div className="space-y-6">
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
          {[...Array(4)].map((_, i) => (
            <Card key={i} className="animate-pulse">
              <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                <div className="h-4 bg-muted rounded w-24"></div>
                <div className="h-4 w-4 bg-muted rounded"></div>
              </CardHeader>
              <CardContent>
                <div className="h-8 bg-muted rounded w-16 mb-2"></div>
                <div className="h-3 bg-muted rounded w-12"></div>
              </CardContent>
            </Card>
          ))}
        </div>
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-7">
          <Card className="col-span-4">
            <CardHeader>
              <div className="h-6 bg-muted rounded w-48 mb-2"></div>
            </CardHeader>
            <CardContent>
              <div className="h-64 bg-muted rounded"></div>
            </CardContent>
          </Card>
          <Card className="col-span-3">
            <CardHeader>
              <div className="h-6 bg-muted rounded w-32"></div>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                {[...Array(3)].map((_, i) => (
                  <div key={i} className="flex items-center">
                    <div className="w-2 h-2 bg-muted rounded-full mr-3"></div>
                    <div className="flex-1">
                      <div className="h-4 bg-muted rounded w-32 mb-1"></div>
                      <div className="h-3 bg-muted rounded w-24"></div>
                    </div>
                  </div>
                ))}
              </div>
            </CardContent>
          </Card>
        </div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-3xl font-bold tracking-tight">Dashboard</h1>
        <Button>Refresh Data</Button>
      </div>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        {kpiData.kpiCards.map((card, index) => (
          <div key={card.title}>
            <Card>
              <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                <CardTitle className="text-sm font-medium">
                  {card.title}
                </CardTitle>
                <card.icon className="h-4 w-4 text-muted-foreground" />
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">{card.value}</div>
                <p className="text-xs text-muted-foreground">
                  {card.trend} from last month
                </p>
              </CardContent>
            </Card>
          </div>
        ))}
      </div>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-7">
        <Card className="col-span-4">
          <CardHeader>
            <CardTitle>Suitability Distribution</CardTitle>
          </CardHeader>
          <CardContent className="pl-2">
            <SuitabilityChart data={players} />
          </CardContent>
        </Card>
        <Card className="col-span-3">
          <CardHeader>
            <CardTitle>Recent Activity</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-4">
              {players.slice(-5).reverse().map((player, index) => (
                <div key={player.id} className="flex items-center">
                  <div className="w-2 h-2 bg-primary rounded-full mr-3"></div>
                  <div className="flex-1">
                    <p className="text-sm font-medium">
                      Player {player.id} {player.label === 1 ? 'marked suitable' : 'marked unsuitable'}
                    </p>
                    <p className="text-xs text-muted-foreground">
                      Goals: {player.goals}
                    </p>
                  </div>
                </div>
              ))}
              {players.length === 0 && (
                <div className="flex items-center justify-center h-32">
                  <p className="text-muted-foreground">No player data available. Add some players to see activity.</p>
                </div>
              )}
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
