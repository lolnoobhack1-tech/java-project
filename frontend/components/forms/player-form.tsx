'use client'

import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { performanceApi } from '@/lib/api'
import { QUERY_KEYS } from '@/lib/constants'
import type { PlayerPerformance } from '@/types'

const playerSchema = z.object({
  playerName: z.string().min(1, 'Player name is required'),
  age: z.number().min(16).max(50),
  position: z.string().min(1, 'Position is required'),
  goals: z.number().min(0),
  assists: z.number().min(0),
  matchesPlayed: z.number().min(0),
  minutesPlayed: z.number().min(0),
  performanceScore: z.number().min(0).max(100),
  label: z.number().default(0),
})

type PlayerFormData = z.infer<typeof playerSchema>

interface PlayerFormProps {
  player?: PlayerPerformance | null
  onClose: () => void
}

export function PlayerForm({ player, onClose }: PlayerFormProps) {
  const [isOpen, setIsOpen] = useState(true)
  const queryClient = useQueryClient()

  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm<PlayerFormData>({
    resolver: zodResolver(playerSchema),
    defaultValues: player ? {
      playerName: player.playerName || '',
      age: player.age || 25,
      position: player.position || 'Forward',
      goals: player.goals || 0,
      assists: player.assists || 0,
      matchesPlayed: player.matchesPlayed || 0,
      minutesPlayed: player.minutesPlayed || 0,
      performanceScore: player.performanceScore || 0,
      label: player.label || 0,
    } : {
      playerName: '',
      age: 25,
      position: 'Forward',
      goals: 0,
      assists: 0,
      matchesPlayed: 0,
      minutesPlayed: 0,
      performanceScore: 0,
      label: 0,
    },
  })

  const createMutation = useMutation({
    mutationFn: (data: PlayerFormData) => performanceApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.players })
      onClose()
      reset()
    },
    onError: (error) => {
      alert('Error adding player: ' + error.message)
    },
  })

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: PlayerFormData }) =>
      performanceApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: QUERY_KEYS.players })
      onClose()
      reset()
    },
    onError: (error) => {
      alert('Error updating player: ' + error.message)
    },
  })

  const onSubmit = (data: PlayerFormData) => {
    if (player) {
      updateMutation.mutate({ id: player.id!, data })
    } else {
      createMutation.mutate(data)
    }
  }

  const handleClose = () => {
    setIsOpen(false)
    onClose()
  }

  return (
    <Dialog open={isOpen} onOpenChange={handleClose}>
      <DialogContent className="sm:max-w-[425px]">
        <DialogHeader>
          <DialogTitle>
            {player ? 'Edit Player' : 'Add New Player'}
          </DialogTitle>
        </DialogHeader>
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="playerName">Player Name</Label>
            <Input
              id="playerName"
              {...register('playerName')}
            />
            {errors.playerName && (
              <p className="text-sm text-error">{errors.playerName.message}</p>
            )}
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="age">Age</Label>
              <Input
                id="age"
                type="number"
                {...register('age', { valueAsNumber: true })}
              />
              {errors.age && (
                <p className="text-sm text-error">{errors.age.message}</p>
              )}
            </div>
            <div className="space-y-2">
              <Label htmlFor="position">Position</Label>
              <Input
                id="position"
                {...register('position')}
              />
              {errors.position && (
                <p className="text-sm text-error">{errors.position.message}</p>
              )}
            </div>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="goals">Goals</Label>
              <Input
                id="goals"
                type="number"
                {...register('goals', { valueAsNumber: true })}
              />
              {errors.goals && (
                <p className="text-sm text-error">{errors.goals.message}</p>
              )}
            </div>
            <div className="space-y-2">
              <Label htmlFor="assists">Assists</Label>
              <Input
                id="assists"
                type="number"
                {...register('assists', { valueAsNumber: true })}
              />
              {errors.assists && (
                <p className="text-sm text-error">{errors.assists.message}</p>
              )}
            </div>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="matchesPlayed">Matches Played</Label>
              <Input
                id="matchesPlayed"
                type="number"
                {...register('matchesPlayed', { valueAsNumber: true })}
              />
              {errors.matchesPlayed && (
                <p className="text-sm text-error">{errors.matchesPlayed.message}</p>
              )}
            </div>
            <div className="space-y-2">
              <Label htmlFor="minutesPlayed">Minutes Played</Label>
              <Input
                id="minutesPlayed"
                type="number"
                {...register('minutesPlayed', { valueAsNumber: true })}
              />
              {errors.minutesPlayed && (
                <p className="text-sm text-error">{errors.minutesPlayed.message}</p>
              )}
            </div>
          </div>
          <div className="space-y-2">
            <Label htmlFor="performanceScore">Performance Score</Label>
            <Input
              id="performanceScore"
              type="number"
              step="0.1"
              {...register('performanceScore', { valueAsNumber: true })}
            />
            {errors.performanceScore && (
              <p className="text-sm text-error">{errors.performanceScore.message}</p>
            )}
          </div>
          <div className="flex justify-end space-x-2">
            <Button type="button" variant="outline" onClick={handleClose}>
              Cancel
            </Button>
            <Button
              type="submit"
              disabled={createMutation.isPending || updateMutation.isPending}
            >
              {player ? 'Update' : 'Create'}
            </Button>
          </div>
        </form>
      </DialogContent>
    </Dialog>
  )
}
