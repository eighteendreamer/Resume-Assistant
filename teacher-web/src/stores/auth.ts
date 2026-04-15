import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { loginTeacher } from '../api/client'
import type { Teacher } from '../types'

const STORAGE_KEY = 'resume-assistant-teacher'

export const useAuthStore = defineStore('auth', () => {
  const teacher = ref<Teacher | null>(loadTeacher())
  const loading = ref(false)

  const isLoggedIn = computed(() => !!teacher.value)

  async function login(account: string, password: string) {
    loading.value = true
    try {
      teacher.value = await loginTeacher(account, password)
      localStorage.setItem(STORAGE_KEY, JSON.stringify(teacher.value))
    } finally {
      loading.value = false
    }
  }

  function logout() {
    teacher.value = null
    localStorage.removeItem(STORAGE_KEY)
  }

  return {
    teacher,
    loading,
    isLoggedIn,
    login,
    logout
  }
})

function loadTeacher(): Teacher | null {
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw) as Teacher
  } catch {
    localStorage.removeItem(STORAGE_KEY)
    return null
  }
}
