'use client'

import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useMutation } from '@tanstack/react-query'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Badge } from '@/components/ui/badge'
import { Progress } from '@/components/ui/progress'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { predictionApi } from '@/lib/api'
import { CheckCircle, XCircle, Brain, TrendingUp, Users, Clock, Target, BarChart3, Zap } from 'lucide-react'
import type { PredictionResult } from '@/types'

const predictSchema = z.object({
  age: z.number().min(16).max(50),
  goals: z.number().min(0),
  assists: z.number().min(0),
  matchesPlayed: z.number().min(0),
  minutesPlayed: z.number().min(0),
  performanceScore: z.number().min(0).max(100),
})

type PredictFormData = z.infer<typeof predictSchema>

export default function PredictPage() {
  const [prediction, setPrediction] = useState<PredictionResult | null>(null)
  const [activeTab, setActiveTab] = useState('single')

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<PredictFormData>({
    resolver: zodResolver(predictSchema),
  })

  const predictMutation = useMutation({
    mutationFn: (data: PredictFormData) => predictionApi.predictAdvanced(data),
    onSuccess: (response) => {
      console.log('Advanced Prediction response:', response)
      setPrediction(response.data)
    },
    onError: (error) => {
      console.error('Advanced Prediction error:', error)
    },
  })

  const onSubmit = (data: PredictFormData) => {
    predictMutation.mutate(data)
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-3xl font-bold tracking-tight flex items-center gap-3">
          <Brain className="h-8 w-8" />
          Advanced AI Prediction Engine
        </h1>
        <Badge variant="outline" className="px-3 py-1">
          <TrendingUp className="h-4 w-4 mr-1" />
          Ensemble Learning
        </Badge>
      </div>

      <Tabs value={activeTab} onValueChange={setActiveTab} className="w-full">
        <TabsList className="grid w-full grid-cols-3">
          <TabsTrigger value="single" className="flex items-center gap-2">
            <Users className="h-4 w-4" />
            Single Player
          </TabsTrigger>
          <TabsTrigger value="batch" className="flex items-center gap-2">
            <Users className="h-4 w-4" />
            Batch Analysis
          </TabsTrigger>
          <TabsTrigger value="analytics" className="flex items-center gap-2">
            <BarChart3 className="h-4 w-4" />
            Team Analytics
          </TabsTrigger>
        </TabsList>

        <TabsContent value="single" className="space-y-6">
          <div className="grid gap-6 lg:grid-cols-2">
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Target className="h-5 w-5" />
                  Player Metrics Input
                </CardTitle>
                <p className="text-sm text-muted-foreground">
                  Enter football player statistics for AI analysis
                </p>
              </CardHeader>
              <CardContent>
                <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
                  <div className="grid grid-cols-2 gap-4">
                    <div className="space-y-2">
                      <Label htmlFor="age">Age</Label>
                      <Input
                        id="age"
                        type="number"
                        placeholder="e.g., 25"
                        {...register('age', { valueAsNumber: true })}
                      />
                      {errors.age && (
                        <p className="text-sm text-red-500">{errors.age.message}</p>
                      )}
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor="goals">Goals</Label>
                      <Input
                        id="goals"
                        type="number"
                        placeholder="e.g., 15"
                        {...register('goals', { valueAsNumber: true })}
                      />
                      {errors.goals && (
                        <p className="text-sm text-red-500">{errors.goals.message}</p>
                      )}
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div className="space-y-2">
                      <Label htmlFor="assists">Assists</Label>
                      <Input
                        id="assists"
                        type="number"
                        placeholder="e.g., 8"
                        {...register('assists', { valueAsNumber: true })}
                      />
                      {errors.assists && (
                        <p className="text-sm text-red-500">{errors.assists.message}</p>
                      )}
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor="matchesPlayed">Matches Played</Label>
                      <Input
                        id="matchesPlayed"
                        type="number"
                        placeholder="e.g., 30"
                        {...register('matchesPlayed', { valueAsNumber: true })}
                      />
                      {errors.matchesPlayed && (
                        <p className="text-sm text-red-500">{errors.matchesPlayed.message}</p>
                      )}
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div className="space-y-2">
                      <Label htmlFor="minutesPlayed">Minutes Played</Label>
                      <Input
                        id="minutesPlayed"
                        type="number"
                        placeholder="e.g., 2700"
                        {...register('minutesPlayed', { valueAsNumber: true })}
                      />
                      {errors.minutesPlayed && (
                        <p className="text-sm text-red-500">{errors.minutesPlayed.message}</p>
                      )}
                    </div>
                    <div className="space-y-2">
                      <Label htmlFor="performanceScore">Performance Score</Label>
                      <Input
                        id="performanceScore"
                        type="number"
                        step="0.1"
                        placeholder="e.g., 85.5"
                        {...register('performanceScore', { valueAsNumber: true })}
                      />
                      {errors.performanceScore && (
                        <p className="text-sm text-red-500">{errors.performanceScore.message}</p>
                      )}
                    </div>
                  </div>
                  <Button
                    type="submit"
                    className="w-full"
                    disabled={predictMutation.isPending}
                    size="lg"
                  >
                    {predictMutation.isPending ? (
                      <>
                        <Brain className="h-4 w-4 mr-2 animate-spin" />
                        Analyzing with AI...
                      </>
                    ) : (
                      <>
                        <Zap className="h-4 w-4 mr-2" />
                        Generate Advanced Prediction
                      </>
                    )}
                  </Button>
                </form>
              </CardContent>
            </Card>

            <div className="space-y-6">
              {prediction ? (
                <Card className="border-2">
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2">
                      <Brain className="h-5 w-5" />
                      AI Prediction Analysis
                    </CardTitle>
                  </CardHeader>
                  <CardContent className="space-y-6">
                    {/* Main Prediction Result */}
                    <div className="flex items-center justify-center space-x-4">
                      {prediction.prediction ? (
                        <CheckCircle className="h-12 w-12 text-green-500" />
                      ) : (
                        <XCircle className="h-12 w-12 text-red-500" />
                      )}
                      <div className="text-center">
                        <h3 className="text-xl font-bold">
                          {prediction.prediction ? 'Suitable Player' : 'Not Suitable Player'}
                        </h3>
                        <Badge variant={prediction.prediction ? 'default' : 'destructive'} className="mt-1">
                          {prediction.confidence.toFixed(1)}% Confidence
                        </Badge>
                      </div>
                    </div>

                    {/* Prediction Details */}
                    <div className="grid gap-4 md:grid-cols-2">
                      <Card>
                        <CardContent className="pt-4">
                          <div className="space-y-3">
                            <div className="flex items-center justify-between">
                              <span className="text-sm font-medium">Model Version</span>
                              <Badge variant="outline">{prediction.modelVersion}</Badge>
                            </div>
                            <div className="flex items-center justify-between">
                              <span className="text-sm font-medium flex items-center gap-1">
                                <Clock className="h-4 w-4" />
                                Processing Time
                              </span>
                              <span className="text-sm text-muted-foreground">
                                {prediction.processingTime}ms
                              </span>
                            </div>
                            <div className="flex items-center justify-between">
                              <span className="text-sm font-medium flex items-center gap-1">
                                <Zap className="h-4 w-4" />
                                Prediction Type
                              </span>
                              <Badge>Ensemble AI</Badge>
                            </div>
                          </div>
                        </CardContent>
                      </Card>

                      <Card>
                        <CardContent className="pt-4">
                          <div className="space-y-2">
                            <h4 className="font-semibold text-sm flex items-center gap-2">
                              <Target className="h-4 w-4" />
                              Feature Importance (SHAP Values)
                            </h4>
                            <div className="space-y-1">
                              {Object.entries(prediction.featureImportance)
                                .sort(([,a], [,b]) => Math.abs(b) - Math.abs(a))
                                .slice(0, 6)
                                .map(([feature, importance]) => (
                                <div key={feature} className="flex items-center justify-between text-sm">
                                  <span className="capitalize">{feature.replace(/([A-Z])/g, ' $1')}</span>
                                  <div className="flex items-center gap-2">
                                    <Progress value={Math.abs(importance) * 100} className="w-16 h-2" />
                                    <span className="text-xs text-muted-foreground w-12 text-right">
                                      {importance.toFixed(2)}
                                    </span>
                                  </div>
                                </div>
                              ))}
                            </div>
                          </div>
                        </CardContent>
                      </Card>
                    </div>

                    {/* Advanced Insights */}
                    <Card className="bg-gradient-to-r from-blue-50 to-purple-50 dark:from-blue-950 dark:to-purple-950">
                      <CardHeader>
                        <CardTitle className="text-lg flex items-center gap-2">
                          <BarChart3 className="h-5 w-5" />
                          AI Analysis Insights
                        </CardTitle>
                      </CardHeader>
                      <CardContent>
                        <div className="grid gap-3 md:grid-cols-3">
                          <div className="text-center">
                            <div className="text-2xl font-bold text-blue-600">
                              {Object.keys(prediction.featureImportance).length}
                            </div>
                            <div className="text-sm text-muted-foreground">Features Analyzed</div>
                          </div>
                          <div className="text-center">
                            <div className="text-2xl font-bold text-purple-600">
                              {(prediction.confidence * 100).toFixed(0)}%
                            </div>
                            <div className="text-sm text-muted-foreground">AI Confidence</div>
                          </div>
                          <div className="text-center">
                            <div className="text-2xl font-bold text-green-600">
                              {prediction.processingTime}
                            </div>
                            <div className="text-sm text-muted-foreground">ms Response Time</div>
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  </CardContent>
                </Card>
              ) : (
                <Card className="border-dashed">
                  <CardContent className="flex flex-col items-center justify-center h-96">
                    <Brain className="h-16 w-16 text-muted-foreground mb-4" />
                    <h3 className="text-lg font-semibold mb-2">Ready for AI Analysis</h3>
                    <p className="text-muted-foreground text-center max-w-sm">
                      Enter player metrics above to get advanced AI predictions with explainability,
                      feature importance, and confidence scores.
                    </p>
                  </CardContent>
                </Card>
              )}
            </div>
          </div>
        </TabsContent>

        <TabsContent value="batch" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Batch Player Analysis</CardTitle>
              <p className="text-sm text-muted-foreground">
                Analyze multiple players simultaneously with advanced ensemble AI
              </p>
            </CardHeader>
            <CardContent>
              <div className="text-center py-12">
                <Users className="h-16 w-16 text-muted-foreground mx-auto mb-4" />
                <h3 className="text-lg font-semibold mb-2">Batch Analysis Coming Soon</h3>
                <p className="text-muted-foreground">
                  Upload CSV files or connect to database for bulk player analysis
                </p>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="analytics" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Team Analytics Dashboard</CardTitle>
              <p className="text-sm text-muted-foreground">
                Advanced analytics with player clustering and performance trends
              </p>
            </CardHeader>
            <CardContent>
              <div className="text-center py-12">
                <BarChart3 className="h-16 w-16 text-muted-foreground mx-auto mb-4" />
                <h3 className="text-lg font-semibold mb-2">Analytics Dashboard Coming Soon</h3>
                <p className="text-muted-foreground">
                  Interactive charts, player comparisons, and career trajectory analysis
                </p>
              </div>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  )
}
