import { ref } from 'vue'

const STORAGE_KEY = 'financial-favorites-user'
const storedUser = localStorage.getItem(STORAGE_KEY)
const currentUser = ref(storedUser ? JSON.parse(storedUser) : null)

export function getUser() {
  return currentUser.value
}

export function useUser() {
  function login(userId) {
    const normalizedId = userId.trim()
    const user = {
      userId: normalizedId,
      email: `${normalizedId}@example.com`,
      debitAccount: '012-345-678901',
    }
    currentUser.value = user
    localStorage.setItem(STORAGE_KEY, JSON.stringify(user))
    return user
  }

  function logout() {
    currentUser.value = null
    localStorage.removeItem(STORAGE_KEY)
  }

  function updateProfile(profile) {
    currentUser.value = { ...currentUser.value, ...profile }
    localStorage.setItem(STORAGE_KEY, JSON.stringify(currentUser.value))
  }

  return { currentUser, login, logout, updateProfile }
}
