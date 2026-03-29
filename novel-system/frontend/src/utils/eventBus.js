import { reactive } from 'vue'

const listeners = reactive(new Map())

export const AvatarEventBus = {
  AVATAR_UPDATE_EVENT: 'avatar-updated',

  on(event, callback) {
    if (!listeners.has(event)) {
      listeners.set(event, new Set())
    }
    listeners.get(event).add(callback)
  },

  off(event, callback) {
    if (listeners.has(event)) {
      listeners.get(event).delete(callback)
      if (listeners.get(event).size === 0) {
        listeners.delete(event)
      }
    }
  },

  emit(event, data) {
    if (listeners.has(event)) {
      listeners.get(event).forEach(callback => {
        try {
          callback(data)
        } catch (error) {
          console.error(`[AvatarEventBus] Error in listener for event "${event}":`, error)
        }
      })
    }
  }
}

export function emitAvatarUpdate(avatarUrl) {
  AvatarEventBus.emit(AvatarEventBus.AVATAR_UPDATE_EVENT, {
    avatar: avatarUrl,
    timestamp: Date.now()
  })
}

export function onAvatarUpdate(callback) {
  AvatarEventBus.on(AvatarEventBus.AVATAR_UPDATE_EVENT, callback)
  return () => {
    AvatarEventBus.off(AvatarEventBus.AVATAR_UPDATE_EVENT, callback)
  }
}