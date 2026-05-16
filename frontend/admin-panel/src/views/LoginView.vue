<template>
  <div class="row justify-content-center mt-5">
    <div class="col-md-4">
      <div class="card shadow">
        <div class="card-header bg-dark text-white text-center">
          <h4><i class="bi bi-chess-queen"></i> FEMEXAJEDREZ</h4>
          <p class="mb-0">Panel de Administración</p>
        </div>
        <div class="card-body">
          <form @submit.prevent="handleLogin">
            <div class="mb-3">
              <label class="form-label">Usuario</label>
              <input v-model="form.username" class="form-control" required>
            </div>
            <div class="mb-3">
              <label class="form-label">Contraseña</label>
              <input v-model="form.password" type="password" class="form-control" required>
            </div>
            <div v-if="error" class="alert alert-danger">{{ error }}</div>
            <button type="submit" class="btn btn-dark w-100" :disabled="loading">
              <span v-if="loading" class="spinner-border spinner-border-sm"></span>
              Iniciar Sesión
            </button>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const error = ref('')
const form = reactive({ username: '', password: '' })

const handleLogin = async () => {
  loading.value = true
  error.value = ''
  try {
    await authStore.login(form)
    router.push('/admin/dashboard')
  } catch (e) {
    error.value = e.response?.data?.message || 'Error de autenticación'
  } finally {
    loading.value = false
  }
}
</script>
