'use client'

import { useMutation, useQuery } from '@tanstack/react-query'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { modelApi } from '@/lib/api'
import { QUERY_KEYS } from '@/lib/constants'
import { Brain, RefreshCw, Database, Clock } from 'lucide-react'

export default function ModelPage() {
  const { data: modelStatus, isLoading } = useQuery({
    queryKey: QUERY_KEYS.modelStatus,
    queryFn: async () => {
      const response = await modelApi.getStatus()
      return response.data
    },
    refetchInterval: 5000, // Poll every 5 seconds
  })

  const retrainMutation = useMutation({
    mutationFn: () => modelApi.retrain(),
    onSuccess: () => {
      // Invalidate and refetch model status
      // Note: This would need to be implemented in the backend
    },
  })

  if (isLoading) {
    return <div className="flex items-center justify-center h-64">Loading...</div>
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-3xl font-bold tracking-tight">Model Management</h1>
      </div>

      <div className="grid gap-6 md:grid-cols-2">
        <div>
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center">
                <Brain className="mr-2 h-5 w-5" />
                Model Status
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium">Status</span>
                <Badge variant={modelStatus?.isTraining ? 'default' : 'secondary'}>
                  {modelStatus?.isTraining ? 'Training' : 'Ready'}
                </Badge>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium">Last Trained</span>
                <span className="text-sm text-muted-foreground">
                  {modelStatus?.lastTrained || 'Never'}
                </span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium">Dataset Size</span>
                <span className="text-sm text-muted-foreground">
                  {modelStatus?.datasetSize || 0} samples
                </span>
              </div>
            </CardContent>
          </Card>
        </div>

        <div>
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center">
                <RefreshCw className="mr-2 h-5 w-5" />
                Model Training
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <p className="text-sm text-muted-foreground">
                Retrain the AI model with the latest player data. This process
                may take several minutes.
              </p>
              <Button
                onClick={() => retrainMutation.mutate()}
                disabled={modelStatus?.isTraining || retrainMutation.isPending}
                className="w-full"
              >
                {retrainMutation.isPending ? (
                  <>
                    <RefreshCw className="mr-2 h-4 w-4 animate-spin" />
                    Retraining...
                  </>
                ) : (
                  <>
                    <RefreshCw className="mr-2 h-4 w-4" />
                    Retrain Model
                  </>
                )}
              </Button>
            </CardContent>
          </Card>
        </div>
      </div>

      <div>
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center">
              <Database className="mr-2 h-5 w-5" />
              Training Logs
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-2">
              {modelStatus?.isTraining ? (
                <div className="flex items-center space-x-2">
                  <RefreshCw className="h-4 w-4 animate-spin" />
                  <span className="text-sm">Model training in progress...</span>
                </div>
              ) : (
                <div className="text-sm text-muted-foreground">
                  No active training sessions. Model is ready for predictions.
                </div>
              )}
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
