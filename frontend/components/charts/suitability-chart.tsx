'use client'

import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip, Legend } from 'recharts'
import type { PlayerPerformance } from '@/types'

interface SuitabilityChartProps {
  data: PlayerPerformance[]
}

const COLORS = ['hsl(var(--success))', 'hsl(var(--error))']

export function SuitabilityChart({ data }: SuitabilityChartProps) {
  const suitable = data.filter(p => p.label === 1).length
  const unsuitable = data.filter(p => p.label === 0).length

  const chartData = [
    { name: 'Suitable', value: suitable, color: COLORS[0] },
    { name: 'Unsuitable', value: unsuitable, color: COLORS[1] },
  ]

  return (
    <ResponsiveContainer width="100%" height={300}>
      <PieChart>
        <Pie
          data={chartData}
          cx="50%"
          cy="50%"
          labelLine={false}
          label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
          outerRadius={80}
          fill="#8884d8"
          dataKey="value"
        >
          {chartData.map((entry, index) => (
            <Cell key={`cell-${index}`} fill={entry.color} />
          ))}
        </Pie>
        <Tooltip />
        <Legend />
      </PieChart>
    </ResponsiveContainer>
  )
}
