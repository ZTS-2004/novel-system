// 事件回调函数类型
type EventCallback = (data: unknown) => void

// 事件监听器映射
const listeners = new Map<string, Set<EventCallback>>()

export const AvatarEventBus = {
  AVATAR_UPDATE_EVENT: 'avatar-updated',

  on(event: string, callback: EventCallback): void {
    if (!listeners.has(event)) {
      listeners.set(event, new Set())
    }
    listeners.get(event)!.add(callback)
  },

  off(event: string, callback: EventCallback): void {
    if (listeners.has(event)) {
      listeners.get(event)!.delete(callback)
      if (listeners.get(event)!.size === 0) {
        listeners.delete(event)
      }
    }
  },

  emit(event: string, data: unknown): void {
    if (listeners.has(event)) {
      listeners.get(event)!.forEach((callback) => {
        try {
          callback(data)
        } catch (error) {
          console.error(`[AvatarEventBus] Error in listener for event "${event}":`, error)
        }
      })
    }
  },
}

interface AvatarUpdateData {
  avatar: string
  timestamp: number
}

export function emitAvatarUpdate(avatarUrl: string): void {
  AvatarEventBus.emit(AvatarEventBus.AVATAR_UPDATE_EVENT, {
    avatar: avatarUrl,
    timestamp: Date.now(),
  } as AvatarUpdateData)
}

export function onAvatarUpdate(callback: (data: AvatarUpdateData) => void): () => void {
  AvatarEventBus.on(AvatarEventBus.AVATAR_UPDATE_EVENT, callback as EventCallback)
  return () => {
    AvatarEventBus.off(AvatarEventBus.AVATAR_UPDATE_EVENT, callback as EventCallback)
  }
}
